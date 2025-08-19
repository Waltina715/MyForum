package com.walnut.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.walnut.constent.RedisConstant;
import com.walnut.enums.FileSaveFolder;
import com.walnut.exception.MyException;
import com.walnut.pojo.dto.LoadForumArticleDto;
import com.walnut.pojo.dto.PostForumArticleDto;
import com.walnut.pojo.dto.UpdateForumArticleDto;
import com.walnut.pojo.entity.ForumArticle;
import com.walnut.pojo.entity.ForumArticleAttachment;
import com.walnut.pojo.entity.ForumArticleAttachmentDownload;
import com.walnut.pojo.entity.ForumBoard;
import com.walnut.pojo.result.PageResult;
import com.walnut.pojo.result.Result;
import com.walnut.pojo.vo.ForumArticleDetailVo;
import com.walnut.pojo.vo.ForumBoardVo;
import com.walnut.properties.SystemProperty;
import com.walnut.service.*;
import com.walnut.utils.FileUtils;
import com.walnut.utils.UserHolder;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

/**
 * @Author walnut
 * @Date 2025/8/4 21:20
 */

@Slf4j
@Service
public class ForumServiceImpl implements ForumService {

    @Resource
    IForumArticleService forumArticleService;

    @Resource
    IForumArticleAttachmentService forumArticleAttachmentService;

    @Resource
    StringRedisTemplate stringRedisTemplate;

    @Resource
    SystemProperty systemProperty;

    @Resource
    IForumBoardService forumBoardService;

    @Resource
    FileService fileService;

    @Resource
    IForumArticleAttachmentDownloadService forumArticleAttachmentDownloadService;

    private static final String[] IMAGE_TYPE = {".jpg", ".jpeg", ".png"};

    @Override
    public Result loadArticle(LoadForumArticleDto loadForumArticleDto) {

        Integer orderType = loadForumArticleDto.getOrderType();
        QueryWrapper<ForumArticle> queryWrapper = new QueryWrapper<>();

        Integer pBoardId = loadForumArticleDto.getPBoardId();
        Integer boardId = loadForumArticleDto.getBoardId();
        queryWrapper.eq(pBoardId != null,"p_board_id", pBoardId);
        queryWrapper.eq(boardId != null,"board_id",boardId);

        //根据orderType设置排序规则，0热门，1发布时间，2最新发布，默认为0
        //首先要先查看置顶，0未置顶，1置顶
        queryWrapper.orderByDesc("top_type");
        if (orderType == null) {
            orderType = 0;
        }
        switch (orderType){
            case 0: {
                //先按阅读量排序，再按点赞量
                queryWrapper.orderByDesc("read_count ","good_count ");
                break;
            }
            case 1: {
                queryWrapper.orderByAsc("post_time");
                break;
            }
            case 2: {
                queryWrapper.orderByDesc("post_time");
                break;
            }
            default:{
                //先按阅读量排序，再按点赞量
                queryWrapper.orderByDesc("read_count ","good_count ");
                break;
            }
        }

        //进行分页查询
        Page<ForumArticle> pageQuery = new Page<>(loadForumArticleDto.getPageNo(),loadForumArticleDto.getPageSize());
        Page<ForumArticle> page = forumArticleService.page(pageQuery, queryWrapper);

        //获取到分页结果
        PageResult pageResult = new PageResult();
        pageResult.setPageNo(loadForumArticleDto.getPageNo());
        pageResult.setPageSize(loadForumArticleDto.getPageSize());
        pageResult.setTotalCount(page.getTotal());


        List<ForumArticle> records = page.getRecords();
        //列表不需要具体内容
        records.stream().forEach(p -> {
            p.setContent(null);
            p.setMarkdownContent(null);
        });
        pageResult.setPageTotal(records.size());
        pageResult.setList(records);

        return Result.success(pageResult);

    }

    @Override
    public Result getArticleDetail(String articleId) {

        ForumArticleDetailVo forumArticleDetailVo = new ForumArticleDetailVo();

        //首先查询文章详细
        ForumArticle forumArticle = forumArticleService.getById(articleId);
        forumArticleDetailVo.setForumArticle(forumArticle);

        //查询附件
        List<ForumArticleAttachment> articleAttachments = forumArticleAttachmentService.query()
                .eq("article_id", articleId)
                .list();
        forumArticleDetailVo.setAttachment(articleAttachments);

        //查询是否点过赞
        //直接从redis中查询是否点了赞
        Long userId = UserHolder.getUser().getUserId();
        Boolean member = stringRedisTemplate.opsForSet().isMember(RedisConstant.ARTICLE_GOOD_KEY + articleId, String.valueOf(userId));

        if(member == null || member == false){
            forumArticleDetailVo.setHaveLike(false);
        }else {
            forumArticleDetailVo.setHaveLike(true);
        }
        return Result.success(forumArticleDetailVo);
    }


    @Override
    public Result doLike(String articleId) {

        Long userId = UserHolder.getUser().getUserId();
        //首先判断是否点过赞了，如果点了，就取消点赞
        Boolean member = stringRedisTemplate.opsForSet()
                .isMember(RedisConstant.ARTICLE_GOOD_KEY + articleId, String.valueOf(userId));

        //TODO 这里后面可以加个异步任务去更新数据库
        if(member == null || member == false){
            stringRedisTemplate.opsForSet()
                    .add(RedisConstant.ARTICLE_GOOD_KEY+articleId,String.valueOf(userId));
            forumArticleService.update()
                    .setSql("good_count = good_count + 1")
                    .eq("article_id", articleId);
        }else{
            stringRedisTemplate.opsForSet()
                    .remove(RedisConstant.ARTICLE_GOOD_KEY+articleId,String.valueOf(userId));
            forumArticleService.update()
                    .setSql("good_count = good_count - 1")
                    .eq("article_id", articleId);
        }

        return Result.success();
    }

    @Override
    public ResponseEntity<org.springframework.core.io.Resource> attachmentDownload(String fileId) {

        try {
            //首先查询附件信息
            ForumArticleAttachment attachment = forumArticleAttachmentService.getById(fileId);
            if(attachment == null){
                throw new MyException("附件不存在！");
            }
            String fileName = attachment.getFileName();


            String BASE_DIR = systemProperty.getProjectFolderPath()+"/file";
            //下载附件
            // 1. 构造完整文件路径
            Path filePath = Paths.get(BASE_DIR, fileName).normalize();
            File file = filePath.toFile();

            // 2. 安全检查：防止路径遍历攻击
            if (!file.getCanonicalPath().startsWith(Paths.get(BASE_DIR).toAbsolutePath().toString())) {
                throw new SecurityException("非法文件路径访问");
            }

            // 3. 验证文件是否存在
            if (!file.exists() || !file.isFile()) {
                throw new FileNotFoundException("文件不存在: " + fileName);
            }
            //获取原始文件名（不带路径）
            String originalFilename = filePath.getFileName().toString();


            // 4.准备资源
            //使用FileSystemResource就可以将流交给spring管理，就不用我们手动关闭
            FileSystemResource resource = new FileSystemResource(file);
            //也可以这样写（但需要手动关闭inputStream流）
            //InputStream inputStream = new FileInputStream(file);
            //InputStreamResource resource = new InputStreamResource(inputStream);

            // 5. 设置响应头
            HttpHeaders headers = new HttpHeaders();

            // 使用 Spring 的 ContentDisposition 自动处理编码
            ContentDisposition contentDisposition = ContentDisposition.attachment()
                    .filename(originalFilename, StandardCharsets.UTF_8) // 自动兼容编码
                    .build();
            headers.setContentDisposition(contentDisposition);
            headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
            headers.add(HttpHeaders.PRAGMA, "no-cache");
            headers.add(HttpHeaders.EXPIRES, "0");

            // 添加内容类型检测（使浏览器能正确识别文件类型）
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            headers.add(HttpHeaders.CONTENT_TYPE, contentType);


            //记录下载记录
            Long userId = UserHolder.getUser().getUserId();
            ForumArticleAttachmentDownload forumArticleAttachmentDownload = forumArticleAttachmentDownloadService.query()
                    .eq("file_id", fileId)
                    .eq("user_id", userId)
                    .eq("article_id", attachment.getArticleId())
                    .one();
            if(forumArticleAttachmentDownload == null){
                forumArticleAttachmentDownload = new ForumArticleAttachmentDownload();
                forumArticleAttachmentDownload.setArticleId(attachment.getArticleId());
                forumArticleAttachmentDownload.setFileId(fileId);
                forumArticleAttachmentDownload.setUserId(userId);
                forumArticleAttachmentDownload.setDownloadCount(1);
            }else {
                forumArticleAttachmentDownload.setDownloadCount(forumArticleAttachmentDownload.getDownloadCount()+1);
            }

            forumArticleAttachmentDownloadService.save(forumArticleAttachmentDownload);


            // 6. 构建响应实体
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(file.length())
                    .body(resource);
        } catch (IOException e) {
            throw new MyException(e.getMessage());
        }

    }

    @Override
    public Result loadBoard4Post() {

        //首先判断该用户是不是管理员，是管理员就可以发特殊板块的信息
        Boolean admin = UserHolder.getUser().getAdmin();

        if(admin){
            return forumBoardService.loadBoard();
        }else{
            return forumBoardService.loadBoardPostNoAdmin();
        }

    }

    @Override
    @Transactional
    public Result postArticle(PostForumArticleDto postForumArticleDto) {


        ForumArticle article = new ForumArticle();
        //需要忽略掉头像和附件字段，因为dto里面的是文件流，和entity类型不匹配
        BeanUtil.copyProperties(postForumArticleDto, article,"cover","attachment");

        //已经用注解检查过参数了
        //首先判断是否查询的到模块
        ForumBoard board = forumBoardService.getById(postForumArticleDto.getBoardId());
        if(board == null){
            throw new MyException("模块不存在");
        }
        article.setBoardName(board.getBoardName());

        if(!postForumArticleDto.getPBoardId().equals(board.getPBoardId())){
            throw new MyException("模块的父模块不匹配");
        }
        if (postForumArticleDto.getPBoardId() != 0) {
            ForumBoard pBoard = forumBoardService.getById(postForumArticleDto.getPBoardId());
            if(pBoard == null){
                throw new MyException("父模块不存在");
            }
            article.setPBoardName(pBoard.getBoardName());
        }

        //如果文本类型是markdown，但是没传入markdown内容就报错
        if(postForumArticleDto.getEditorType() == 1 && StrUtil.isBlank(postForumArticleDto.getMarkdownContent())){
            throw new MyException("编辑器类型和内容有误！");
        }


        //查看是否有封面
        MultipartFile cover = postForumArticleDto.getCover();


        //获取图片后缀
        String fileSuffix = FileUtils.getFileSuffix(cover.getOriginalFilename());
        if (!ArrayUtil.contains(IMAGE_TYPE,fileSuffix)){
            throw new MyException("文件格式错误,封面只支持"+ Arrays.toString(IMAGE_TYPE));
        }
        try {
            if(cover != null){
                //上传封面到本地
                String s = FileUtils.saveFile(cover, systemProperty.getProjectFolderPath(), FileSaveFolder.COVER, fileSuffix);
                article.setCover(s);
            }
        } catch (IOException e) {
            log.error("封面上传失败",e);
            throw new MyException("封面上传失败！");
        }

        article.setGoodCount(0);
        article.setCommentCount(0);
        article.setReadCount(0);

        //查看是否有附件
        MultipartFile attachment = postForumArticleDto.getAttachment();
        if(attachment != null){
            article.setAttachmentType(1);
        }else{
            article.setAttachmentType(0);
        }

        article.setPostTime(LocalDateTime.now());
        article.setLastUpdateTime(LocalDateTime.now());

        //保存到数据库,目的是为了得到主键返回后的主键，以便插入附件表中
        forumArticleService.save(article);

        if(attachment != null){
            ForumArticleAttachment attachment1 = fileService.uploadAttachment(attachment, article.getArticleId());
            //保存到数据库
            forumArticleAttachmentService.save(attachment1);
        }

        return Result.success(article.getArticleId());
    }

    @Override
    public Result updateArticle(UpdateForumArticleDto updateForumArticleDto) {

        ForumArticle article = forumArticleService.getById(updateForumArticleDto.getArticleId());
        if(article == null){
            throw new MyException("文章不存在！");
        }

        //查看是否是文章作者
        if(!article.getUserId().equals(UserHolder.getUser().getUserId())){
            throw new MyException("非作者无权修改");
        }

        //需要忽略掉头像和附件字段，因为dto里面的是文件流，和entity类型不匹配
        BeanUtil.copyProperties(updateForumArticleDto, article,"cover","attachment");

        //已经用注解检查过参数了
        //首先判断是否查询的到模块
        ForumBoard board = forumBoardService.getById(updateForumArticleDto.getBoardId());
        if(board == null){
            throw new MyException("模块不存在");
        }
        article.setBoardName(board.getBoardName());

        if(!updateForumArticleDto.getPBoardId().equals(board.getPBoardId())){
            throw new MyException("模块的父模块不匹配");
        }
        if (updateForumArticleDto.getPBoardId() != 0) {
            ForumBoard pBoard = forumBoardService.getById(updateForumArticleDto.getPBoardId());
            if(pBoard == null){
                throw new MyException("父模块不存在");
            }
            article.setPBoardName(pBoard.getBoardName());
        }

        //如果文本类型是markdown，但是没传入markdown内容就报错
        if(updateForumArticleDto.getEditorType() == 1 && StrUtil.isBlank(updateForumArticleDto.getMarkdownContent())){
            throw new MyException("编辑器类型和内容有误！");
        }


        //查看是否有封面
        MultipartFile cover = updateForumArticleDto.getCover();



        try {
            if(cover != null){

                //获取图片后缀
                String fileSuffix = FileUtils.getFileSuffix(cover.getOriginalFilename());
                if (!ArrayUtil.contains(IMAGE_TYPE,fileSuffix)){
                    throw new MyException("文件格式错误,封面只支持"+ Arrays.toString(IMAGE_TYPE));
                }

                //先删除原本的封面
                String coverPath = article.getCover();
                FileUtils.deleteFile(systemProperty.getProjectFolderPath(),coverPath,FileSaveFolder.COVER);

                //上传封面到本地
                String s = FileUtils.saveFile(cover, systemProperty.getProjectFolderPath(), FileSaveFolder.COVER, fileSuffix);
                article.setCover(s);

            }
        } catch (MyException e) {
            log.error(e.getMessage());
            throw new MyException(e.getMessage());
        } catch (IOException e) {
            log.error("封面上传失败",e);
            throw new MyException("封面上传失败！");
        }


        article.setGoodCount(0);
        article.setCommentCount(0);
        article.setReadCount(0);


        article.setPostTime(LocalDateTime.now());
        article.setLastUpdateTime(LocalDateTime.now());

        //保存到数据库，以便插入附件表中
        forumArticleService.save(article);


        //首先判断现在还存在的附件id,并删除已经不存在的附件
        List<ForumArticleAttachment> articleAttachments = forumArticleAttachmentService.query().eq("article_id", updateForumArticleDto.getArticleId())
                .list();
        String[] attachmentIds = updateForumArticleDto.getAttachmentIds() == null ? new String[0] : updateForumArticleDto.getAttachmentIds();

        //过滤掉已经存在的id
        List<String> listDelete = articleAttachments.stream().filter(a -> {
            if (ArrayUtil.contains(attachmentIds, a.getFileId())) {
                return false;
            } else {
                //将这些文件从本地删除
                try {
                    FileUtils.deleteFile(systemProperty.getProjectFolderPath(), a.getFilePath(), FileSaveFolder.ATTACHMENT);
                } catch (IOException e) {
                    log.error("附件删除失败", e);
                }

                //true表示保留
                return true;
            }
        }).map(a -> a.getFileId()).toList();

        //一次性从数据库删除
        forumArticleAttachmentService.removeByIds(listDelete);



        //查看是否有新的附件
        MultipartFile[] attachment = updateForumArticleDto.getAttachment();
        if(attachment != null && attachment.length > 0){

            //保存新的数据到数据库
            List<ForumArticleAttachment> listAdd = new ArrayList<>();
            for (MultipartFile att : attachment) {
                ForumArticleAttachment attachment1 = fileService.uploadAttachment(att, article.getArticleId());
                listAdd.add(attachment1);
            }
            //保存到数据库
            forumArticleAttachmentService.saveBatch(listAdd);
        }

        return Result.success(article.getArticleId());

    }

    @Override
    public Result search(String keyword,Integer pageNo,Integer pageSize) {

        //根据文章标题进行模糊搜索
        if(pageNo == null || pageNo < 1){
            pageNo = 1;
        }
        if(pageSize == null || pageSize < 1){
            pageSize = 20;
        }
        Page<ForumArticle> articlePage = forumArticleService.query()
                .like(keyword != null, "title", keyword)
                .orderByDesc("post_time")
                .page(new Page<>(pageNo, pageSize));

        PageResult pr = new PageResult();
        pr.setPageNo(pageNo);
        pr.setPageSize(pageSize);
        pr.setTotalCount(articlePage.getTotal());
        pr.setList(articlePage.getRecords());
        pr.setPageTotal(articlePage.getRecords().size());
        return Result.success(pr);
    }

    @Override
    public Result delArticle(String articleId) {
        boolean b = forumArticleService.removeById(articleId);
        if(b){
            return Result.success();
        }else {
            return Result.fail("删除失败");
        }

    }

    @Override
    public void auditArticle(String articleId) {

        forumArticleService.update()
                .eq("article_id", articleId)
                .set("status",1);
    }

    @Override
    public Result topArticle(String articleId, Integer topType) {

        ForumArticle article = forumArticleService.getById(articleId);
        if(article == null){
            throw new MyException("文章不存在");
        }

        topType = topType == null ? 0 : topType;
        if(!topType.equals(article.getTopType())){
            forumArticleService.update()
                    .eq("article_id", articleId)
                    .set("top_type", topType)
                    .update();
        }

        return Result.success();


    }


}