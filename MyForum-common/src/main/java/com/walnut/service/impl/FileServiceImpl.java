package com.walnut.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.walnut.enums.FileSaveFolder;
import com.walnut.exception.MyException;
import com.walnut.pojo.entity.ForumArticle;
import com.walnut.pojo.entity.ForumArticleAttachment;
import com.walnut.pojo.entity.ForumArticleAttachmentDownload;
import com.walnut.pojo.result.Result;
import com.walnut.properties.SystemProperty;
import com.walnut.service.FileService;
import com.walnut.service.IForumArticleAttachmentService;
import com.walnut.service.IForumArticleService;
import com.walnut.utils.FileUtils;
import com.walnut.utils.UserHolder;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @Author walnut
 * @Date 2025/8/5 18:34
 */

@Service
@Slf4j
public class FileServiceImpl implements FileService {

    @Resource
    SystemProperty systemProperty;


    @Resource
    IForumArticleService forumArticleService;

    @Resource
    IForumArticleAttachmentService forumArticleAttachmentService;

    private static final String DEFAULT_AVATAR = "default.png";

    private static final String[] IMAGE_TYPE = {".jpg", ".jpeg", ".png"};
    private static final String[] AVATAR_TYPE = {".jpg", ".jpeg", ".png"};
    private static final String[] ATTACHMENT_TYPE = {".jpg", ".jpeg", ".png",".zip",".rar",".doc",".docx",".pdf"};


    @Override
    public Result uploadImage(MultipartFile file) {

        //获取到文件后缀(带上.)
        String originalFilename = file.getOriginalFilename();
        String fileSuffix = FileUtils.getFileSuffix(originalFilename);

        boolean in = ArrayUtil.contains(IMAGE_TYPE, fileSuffix);
        if(StrUtil.isBlank(fileSuffix)||!in){
            throw new MyException("上传文件格式不符合");
        }
        try {

            String filePath = FileUtils.saveFile(file, systemProperty.getProjectFolderPath(), FileSaveFolder.IMAGE, fileSuffix);
            Map<String,String> map = new HashMap<>();
            map.put("filePath",filePath);
            return Result.success(map);

        } catch (IOException e) {
            log.error("文件上传失败",e);
            throw new MyException("文件上传失败");
        }
    }


    @Override
    public ForumArticleAttachment uploadAttachment(MultipartFile file,String articleId) {


        ForumArticleAttachment attachment = new ForumArticleAttachment();

        //获取到文件后缀(带上.)
        String originalFilename = file.getOriginalFilename();
        String fileSuffix = FileUtils.getFileSuffix(originalFilename);

        attachment.setFileName(originalFilename);


        ForumArticle article = forumArticleService.getById(articleId);
        if(article==null){
            throw new MyException("文章不存在！");
        }
        attachment.setArticleId(articleId);
        attachment.setDownloadCount(0);
        attachment.setFileSize(file.getSize());


        boolean in = ArrayUtil.contains(ATTACHMENT_TYPE, fileSuffix);
        if(StrUtil.isBlank(fileSuffix)||!in){
            throw new MyException("上传文件格式不符合");
        }
        try {

            String filePath = FileUtils.saveFile(file, systemProperty.getProjectFolderPath(), FileSaveFolder.ATTACHMENT, fileSuffix);
            attachment.setFilePath(filePath);

        } catch (IOException e) {
            log.error("文件上传失败",e);
            throw new MyException("文件上传失败");
        }

        return attachment;
    }


    /**
     * 获取文件
     * @param filePath 文件路径（在文件保存目录后面的路径）
     * @param fileSaveFolder （文件保存目录枚举[同时也可以判断需要获取的文件类型]）
     * @return 默认返回的ResponseEntity<org.springframework.core.io.Resource> 是不缓存的
     */
    @Override
    public ResponseEntity<org.springframework.core.io.Resource> getFile(String filePath,FileSaveFolder fileSaveFolder) {


        //项目路径
        String projectFolderPath = systemProperty.getProjectFolderPath();
        //文件种类路径
        String folder = fileSaveFolder.getFolder();

        Path path = Paths.get(projectFolderPath, folder, filePath);
        File file = path.toFile();


        // 3. 验证文件是否存在
        if (!file.exists() || !file.isFile()) {
            throw new MyException("文件不存在");
        }
        try{
            //获取原始文件名（不带路径）
            String originalFilename = path.getFileName().toString();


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
            //解决中文问题
            headers.setContentDisposition(contentDisposition);


            headers.add(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate");
            headers.add(HttpHeaders.PRAGMA, "no-cache");
            headers.add(HttpHeaders.EXPIRES, "0");

            // 添加内容类型检测（使浏览器能正确识别文件类型）
            String contentType = Files.probeContentType(path);
            if (contentType == null) {
                //application/octet-stream 是一种 MIME 类型，用于表示任意的二进制数据。
                contentType = "application/octet-stream";
            }
            headers.add(HttpHeaders.CONTENT_TYPE, contentType);

            // 6. 构建响应实体
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(file.length())
                    .body(resource);
        } catch (IOException e) {
            throw new MyException("文件获取失败");
        }

    }

    @Override
    public ResponseEntity<org.springframework.core.io.Resource> getAvatar(String userId) {

        //头像图片的名字是以userId开头的
        //首先查看头像图片是什么格式的，以及是否存在
        File file = null;
        String filename = null;
        for (int i = 0; i < AVATAR_TYPE.length; i++) {

            filename = userId + AVATAR_TYPE[i];
            file = Paths.get(systemProperty.getProjectFolderPath(),FileSaveFolder.AVATAR.getFolder(),filename).toFile();
            if(file.exists()){
                break;
            }
        }

        //如果最后还是null,就使用默认头像
        if(!file.exists()){
            filename = DEFAULT_AVATAR;
        }

        //返回给前端
        ResponseEntity<org.springframework.core.io.Resource> entity = getFile(filename, FileSaveFolder.AVATAR);
        return entity;
    }


}
