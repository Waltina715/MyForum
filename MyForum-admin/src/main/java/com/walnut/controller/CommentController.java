package com.walnut.controller;

import com.walnut.annotation.GlobalInterceptor;
import com.walnut.annotation.ParamCheck;
import com.walnut.pojo.dto.LoadCommentDto;
import com.walnut.pojo.dto.PostCommentDto;
import com.walnut.pojo.result.Result;
import com.walnut.service.IForumCommentService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

/**
 * @Author walnut
 * @Date 2025/8/5 1:16
 */

@RestController()
@RequestMapping("/comment")
public class CommentController {

    @Resource
    IForumCommentService forumCommentService;


    /**
     * 加载评论
     * @param loadCommentDto
     * @return
     */
    @GetMapping("/loadComment")
    public Result loadComment(LoadCommentDto loadCommentDto) {
        return forumCommentService.loadComment(loadCommentDto);
    }



    /**
     * 置顶/取消置顶
     * @param commentId 评论ID
     * @param topType 置顶类型 0:取消置顶 1:置顶
     * @return
     */
    @GetMapping("/changeTopType")
    public Result changeTopType(@RequestParam(name = "commentId") Integer commentId,@RequestParam(name = "topType")Integer topType) {
        return forumCommentService.changeTopType(commentId,topType);
    }

    /**
     * 删除评论
     * @param articleId
     * @param commentId
     * @return
     */
    @DeleteMapping("/delComment")
    public Result delComment(@RequestParam(name = "articleId") String articleId,
                             @RequestParam(name = "commentId") Integer commentId
                             ){
        return forumCommentService.delComment(articleId,commentId);
    }


    /**
     * 审核评论
     * @param commentId
     * @return
     */
    @GetMapping("/auditComment")
    public Result auditComment(@RequestParam(name = "commentId") Integer commentId){
        forumCommentService.auditComment(commentId);
        return Result.success();
    }



}
