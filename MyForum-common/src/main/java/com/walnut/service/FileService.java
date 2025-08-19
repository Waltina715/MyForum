package com.walnut.service;

import com.walnut.enums.FileSaveFolder;
import com.walnut.pojo.entity.ForumArticleAttachment;
import com.walnut.pojo.result.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author walnut
 * @Date 2025/8/5 18:34
 */
public interface FileService {
    Result uploadImage(MultipartFile file);
    ForumArticleAttachment uploadAttachment(MultipartFile file, String articleId);

    ResponseEntity<Resource> getFile(String filePath, FileSaveFolder fileSaveFolder);

    ResponseEntity<Resource> getAvatar(String userId);
}
