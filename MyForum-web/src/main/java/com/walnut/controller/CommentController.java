package com.walnut.controller;

import com.walnut.annotation.GlobalInterceptor;
import com.walnut.annotation.ParamCheck;
import com.walnut.pojo.dto.LoadCommentDto;
import com.walnut.pojo.dto.PostCommentDto;
import com.walnut.pojo.result.Result;
import com.walnut.service.IForumCommentService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author walnut
 * @Date 2025/8/5 1:16
 */

@RestController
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
     * 点赞评论
     * @param commentId
     * @return
     */
    @GetMapping("/doLike")
    @GlobalInterceptor(checkLogin = true)
    public Result doLike(@RequestParam(name = "commentId") Integer commentId) {
        return forumCommentService.doLike(commentId);
    }


    /**
     * 置顶/取消置顶
     * @param commentId 评论ID
     * @param topType 置顶类型 0:取消置顶 1:置顶
     * @return
     */
    @GetMapping("/changeTopType")
    @GlobalInterceptor(checkLogin = true)
    public Result changeTopType(@RequestParam(name = "commentId") Integer commentId,@RequestParam(name = "topType")Integer topType) {
        return forumCommentService.changeTopType(commentId,topType);
    }

    @PostMapping("/postComment")
    @GlobalInterceptor(checkLogin = true)
    public Result postComment(HttpServletRequest request,@ParamCheck(required = true) PostCommentDto postCommentDto){
        return forumCommentService.postComment(request,postCommentDto);
    }
}
