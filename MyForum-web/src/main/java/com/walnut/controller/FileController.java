package com.walnut.controller;

import com.walnut.annotation.GlobalInterceptor;
import com.walnut.enums.FileSaveFolder;
import com.walnut.pojo.entity.ForumArticleAttachment;
import com.walnut.pojo.result.Result;
import com.walnut.service.FileService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author walnut
 * @Date 2025/8/5 18:32
 */

@RestController
@RequestMapping("/file")
public class FileController {

    @Resource
    FileService fileService;

    /**
     * 上传图片
     * @param file
     * @return
     */
    @GetMapping("/uploadImage")
    public Result uploadImage(MultipartFile file) {
        return fileService.uploadImage(file);
    }

    /**
     * 上传附件
     * @param file
     * @param articleId
     * @return
     */
    @GetMapping("/uploadAttachment")
    @GlobalInterceptor(checkLogin = true)
    public Result uploadAttachment(MultipartFile file,String articleId) {
        ForumArticleAttachment attachment = fileService.uploadAttachment(file, articleId);
        Map<String,String> map = new HashMap<>();
        map.put("filePath",attachment.getFilePath());
        return Result.success(map);
    }


    /**
     * 获取图片
     * @param year
     * @param month
     * @param day
     * @param imageName
     * @return
     */
    @GetMapping("/getImage/{year}/{month}/{day}/{imageName}")
    public ResponseEntity<org.springframework.core.io.Resource> getImage(
            @PathVariable String year,
            @PathVariable String month,
            @PathVariable String day,
            @PathVariable String imageName
    ){

        String filePath = Paths.get(year, month, day, imageName).toString();
        return fileService.getFile(filePath, FileSaveFolder.IMAGE);
    }


    /**
     * 获取头像
     * @param userId
     * @return
     */
    @GetMapping("/getAvatar/{userId}")
    public ResponseEntity<org.springframework.core.io.Resource> getAvatar(@PathVariable String userId){
        return fileService.getAvatar(userId);
    }


}
