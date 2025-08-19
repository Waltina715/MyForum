package com.walnut.service;

import com.walnut.pojo.dto.LoadForumArticleDto;
import com.walnut.pojo.dto.PostForumArticleDto;
import com.walnut.pojo.dto.UpdateForumArticleDto;
import com.walnut.pojo.result.Result;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

/**
 * @Author walnut
 * @Date 2025/8/4 21:20
 */
public interface ForumService {
    Result loadArticle(LoadForumArticleDto loadForumArticleDto);

    Result getArticleDetail(String articleId);

    Result doLike(String articleId);

    ResponseEntity<Resource> attachmentDownload(String fileId);

    Result loadBoard4Post();

    Result postArticle(PostForumArticleDto postForumArticleDto);

    Result updateArticle(UpdateForumArticleDto updateForumArticleDto);

    Result search(String keyword,Integer pageNo,Integer pageSize);

    Result delArticle(String articleId);

    void auditArticle(String articleId);

    Result topArticle(String articleId, Integer topType);
}
