package com.walnut.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.walnut.pojo.dto.LoadCommentDto;
import com.walnut.pojo.dto.PostCommentDto;
import com.walnut.pojo.entity.ForumComment;
import com.walnut.pojo.result.Result;
import jakarta.servlet.http.HttpServletRequest;

/**
 * @Author walnut
 * @Date 2025/8/5 1:21
 */
public interface IForumCommentService extends IService<ForumComment> {
    Result loadComment(LoadCommentDto loadCommentDto);

    Result doLike(Integer commentId);

    Result changeTopType(Integer commentId, Integer topType);

    Result postComment(HttpServletRequest request, PostCommentDto postCommentDto);

    Result delComment(String articleId, Integer commentId);

    void auditComment(Integer commentId);
}
