package com.walnut.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.walnut.constent.RedisConstant;
import com.walnut.enums.CommentStatus;
import com.walnut.enums.CommentTopType;
import com.walnut.enums.FileSaveFolder;
import com.walnut.exception.MyException;
import com.walnut.mapper.ForumCommentMapper;
import com.walnut.pojo.dto.LoadCommentDto;
import com.walnut.pojo.dto.PostCommentDto;
import com.walnut.pojo.entity.ForumArticle;
import com.walnut.pojo.entity.ForumComment;
import com.walnut.pojo.entity.UserInfo;
import com.walnut.pojo.result.PageResult;
import com.walnut.pojo.result.Result;
import com.walnut.pojo.vo.ForumCommentVo;
import com.walnut.pojo.vo.UserVo;
import com.walnut.properties.SystemProperty;
import com.walnut.service.IForumArticleService;
import com.walnut.service.IForumCommentService;
import com.walnut.service.IUserInfoService;
import com.walnut.utils.FileUtils;
import com.walnut.utils.HttpUtils;
import com.walnut.utils.UserHolder;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author walnut
 * @Date 2025/8/5 1:21
 */

@Service
public class ForumCommentServiceImpl extends ServiceImpl<ForumCommentMapper, ForumComment> implements IForumCommentService {


    @Resource
    StringRedisTemplate stringRedisTemplate;

    @Resource
    IForumArticleService forumArticleService;

    @Resource
    IUserInfoService userInfoService;
    @Autowired
    private SystemProperty systemProperty;

    @Override
    public Result loadComment(LoadCommentDto loadCommentDto) {

        //查询分页条件内的父评论,pid为0
        QueryWrapper<ForumComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("article_id", loadCommentDto.getArticleId());
        queryWrapper.eq("p_comment_id",0);

        //查看按什么排序
        Integer orderType = loadCommentDto.getOrderType();

        //先查置顶
        queryWrapper.orderByDesc("top_type");

        if(orderType == null || orderType == 0){
            queryWrapper.orderByDesc("good_count");
            queryWrapper.orderByDesc("post_time");
        } else if (orderType == 1) {
            queryWrapper.orderByDesc("post_time");
        }else{
            queryWrapper.orderByDesc("good_count");
            queryWrapper.orderByDesc("post_time");
        }

        Page<ForumComment> pageQuery = new Page<>(loadCommentDto.getPageNo(), loadCommentDto.getPageSize());
        IPage<ForumComment> page = this.page(pageQuery, queryWrapper);

        List<ForumComment> records = page.getRecords();
        long total = page.getTotal();

        List<ForumCommentVo> forumCommentVos = new ArrayList<>();

        UserVo user = UserHolder.getUser();
        Long userId = null;
        if(user != null){
            userId = user.getUserId();
        }


        //然后再去遍历点赞信息
        for (ForumComment record : records) {
            ForumCommentVo vo = new ForumCommentVo();
            BeanUtil.copyProperties(record, vo);

            //查看该用户是否点赞了该评论
            Boolean memeber =  stringRedisTemplate.opsForSet()
                    .isMember(RedisConstant.COMMENT_GOOD_KEY+record.getCommentId(),String.valueOf(userId));

            if(memeber == null || !memeber){
                vo.setLikeType(0);
            }else{
                vo.setLikeType(1);
            }
            forumCommentVos.add(vo);
        }

        //为减少查询次数，先直接查询该文章的所有二级评论，再进行分类
        List<Integer> pCommentIdList = records.stream().map(r -> r.getCommentId()).collect(Collectors.toList());
        List<ForumComment> clist = query().eq("article_id", loadCommentDto.getArticleId())
                .in("p_comment_id", pCommentIdList)
                .list();

        Map<Integer, List<ForumCommentVo>> collect = clist.stream()
                .map(c -> {
                    ForumCommentVo vo = new ForumCommentVo();
                    BeanUtil.copyProperties(c, vo);
                    return vo;
                }).collect(Collectors.groupingBy(c -> c.getPCommentId()));

        forumCommentVos.forEach(
                vo -> vo.setChildren(collect.get(vo.getCommentId()))
        );


        //封装成分页对象
        PageResult<ForumCommentVo> pageResult = new PageResult<>();
        pageResult.setPageNo(loadCommentDto.getPageNo());
        pageResult.setPageSize(loadCommentDto.getPageSize());
        pageResult.setTotalCount(total);
        pageResult.setPageTotal(forumCommentVos.size());
        pageResult.setList(forumCommentVos);

        return Result.success(pageResult);

    }

    @Override
    public Result doLike(Integer commentId) {

        Long userId = UserHolder.getUser().getUserId();
        //首先判断是否点过赞了，如果点了，就取消点赞
        Boolean member = stringRedisTemplate.opsForSet()
                .isMember(RedisConstant.COMMENT_GOOD_KEY + commentId, String.valueOf(userId));


        //TODO 这里后面可以加个异步任务去更新数据库
        if(member == null || !member){
            stringRedisTemplate.opsForSet()
                    .add(RedisConstant.COMMENT_GOOD_KEY+commentId,String.valueOf(userId));
            update().setSql("good_count = good_count + 1")
                    .eq("comment_id", commentId);
        }else{
            stringRedisTemplate.opsForSet()
                    .remove(RedisConstant.COMMENT_GOOD_KEY+commentId,String.valueOf(userId));
            update().setSql("good_count = good_count - 1")
                    .eq("comment_id", commentId);
        }

        return Result.success();

    }

    @Override
    public Result changeTopType(Integer commentId, Integer topType) {

        //置顶类型 0:取消置顶 1:置顶
        //首先查询评论
        ForumComment comment = getById(commentId);
        if(comment == null){
            throw new MyException("评论不存在!");
        }

        //查看topType是否符合规范
        if(!(topType == 0 || topType == 1)){
            throw new MyException("置顶类型不合规范！");
        }

        Long userId = UserHolder.getUser().getUserId();
        //查看该评论对应的文章作者是否是操作人
        ForumArticle forumArticle = forumArticleService.getById(comment.getArticleId());
        if(forumArticle == null){
            throw new MyException("文章不存在！");
        }

        Boolean admin = UserHolder.getUser().getAdmin();
        if(!userId.equals(forumArticle.getUserId())||!admin){
            throw new MyException("权限不足，不能评论！");
        }
        //更改状态
        update().set("top_type", topType)
                .eq("comment_id", commentId);

        return Result.success();
    }

    @Override
    public Result postComment(HttpServletRequest request, PostCommentDto postCommentDto) {

        String articleId = postCommentDto.getArticleId();
        ForumArticle forumArticle = forumArticleService.getById(articleId);
        if(forumArticle == null){
            throw new MyException("文章不存在，评论失败");
        }

        MultipartFile image = postCommentDto.getImage();
        String content = postCommentDto.getContent();
        Long replyUserId = postCommentDto.getReplyUserId();
        Integer pCommentId = postCommentDto.getPCommentId();

        if(StrUtil.isBlank(content) && (image == null || image.isEmpty()) ){
            throw new MyException("评论不允许为空");
        }


        //不需要判断pCommentId是否为null，我已经通过注解@ParamCheck校验了
        if(replyUserId == null && pCommentId != 0){
            throw new MyException("评论出错啦！一级评论和二级评论不能同时设置");
        }

        ForumComment comment = new ForumComment();

        if(pCommentId != 0){
            ForumComment byId = getById(pCommentId);
            if(byId == null){
                throw new MyException("回复的评论不存在！");
            }
        }

        if(replyUserId != null){
            UserInfo replyUser = userInfoService.getById(replyUserId);
            if(replyUser == null){
                throw new MyException("回复人不存在！");
            }
            comment.setReplyUserId(replyUser.getUserId());
            comment.setReplyNickName(replyUser.getNickName());
        }
        BeanUtil.copyProperties(postCommentDto, comment);
        comment.setPCommentId(pCommentId);
        comment.setArticleId(articleId);
        comment.setContent(content);
        comment.setPostTime(LocalDateTime.now());
        comment.setGoodCount(0);
        comment.setStatus(CommentStatus.NO_VERIFY.getStatus());
        comment.setUserIpAddress(HttpUtils.getIpAddress(request));
        comment.setTopType(CommentTopType.NO_TOP.getStatus());

        try {
            if(image != null && !image.isEmpty()){
                String fileSuffix = FileUtils.getFileSuffix(image.getOriginalFilename());
                String path = FileUtils.saveFile(image, systemProperty.getProjectFolderPath(), FileSaveFolder.IMAGE, fileSuffix);
                comment.setImgPath(path);
            }
        } catch (IOException e) {
            log.error("上传图片失败",e);
            throw new MyException("上传图片失败！");
        }

        save(comment);
        return Result.success();
    }

    @Override
    @Transactional
    public Result delComment(String articleId, Integer commentId) {

        ForumArticle forumArticle = forumArticleService.getById(articleId);
        if(forumArticle == null){
            throw new MyException("文章不存在！");
        }
        ForumComment comment = getById(commentId);
        if(comment == null){
            throw new MyException("评论不存在");
        }

        if(!comment.getArticleId().equals(articleId)){
            throw new MyException("评论和文章不匹配");
        }

        //如果是一级评论，需要将文章的评论数-1
        if(comment.getPCommentId() == 0){
            forumArticleService.update()
                    .eq("article_id", comment.getArticleId())
                    .setSql("comment_count = comment_count - 1")
                    .update();
        }
        //查询所有子评论
        List<ForumComment> forumCommentList = query().eq("p_comment_id", commentId)
                .select("comment_id")
                .list();

        List<Integer> list = forumCommentList.stream().map(c -> c.getCommentId())
                .toList();
        list.add(commentId);

        //批量删除
        removeBatchByIds(list);
        return Result.success();

    }

    @Override
    public void auditComment(Integer commentId) {


        ForumComment comment = getById(commentId);
        if(comment == null){
            throw new MyException("评论不存在");
        }
        update().eq("comment_id", commentId)
                .set("status",1)
                .update();
    }
}
