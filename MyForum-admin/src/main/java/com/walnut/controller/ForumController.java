package com.walnut.controller;

import com.walnut.annotation.GlobalInterceptor;
import com.walnut.annotation.ParamCheck;
import com.walnut.pojo.dto.LoadForumArticleDto;
import com.walnut.pojo.dto.PostForumArticleDto;
import com.walnut.pojo.dto.UpdateForumArticleDto;
import com.walnut.pojo.result.Result;
import com.walnut.service.ForumService;
import jakarta.annotation.Resource;
import org.apache.ibatis.annotations.Delete;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @Author walnut
 * @Date 2025/8/4 16:39
 */

@RestController
@RequestMapping("/forum")
public class ForumController {


    @Resource
    ForumService forumService;


    /**
     * 加载文章列表
     * @param loadForumArticleDto
     * @return
     */
    @GetMapping("/loadArticle")
    public Result loadArticle(LoadForumArticleDto loadForumArticleDto){
        return forumService.loadArticle(loadForumArticleDto);
    }


    /**
     * 删除文章
     * @param articleId
     * @return
     */
    @DeleteMapping("/delArticle")
    public Result delArticle(@RequestParam(name = "articleId") String articleId){
        return forumService.delArticle(articleId);
    }


    /**
     * 审核文章
     * @param articleId
     * @return
     */
    @GetMapping("/auditArticle")
    public Result auditArticle(@RequestParam(name = "articleId") String articleId){
        forumService.auditArticle(articleId);
        return Result.success();
    }

    /**
     * 置顶文章
     * @param articleId
     * @return
     */
    @GetMapping("/topArticle")
    public Result topArticle(@RequestParam(name = "articleId") String articleId,
                             @RequestParam(name = "topType")  Integer topType){
        return forumService.topArticle(articleId,topType);
    }



    /**
     * 获取文章详细
     * @param articleId
     * @return
     */
    @GetMapping("/getArticleDetail")
    public Result getArticleDetail(@RequestParam(name = "articleId",required = true) String articleId){
        return forumService.getArticleDetail(articleId);

    }


    /**
     * 下载附件
     * @param fileId
     * @return
     */
    @GetMapping("/attachmentDownload")
    public ResponseEntity<org.springframework.core.io.Resource> attachmentDownload(@RequestParam(name = "fileId",required = true) String fileId){
        return forumService.attachmentDownload(fileId);
    }


    /**
     * 获取文章发布时可以选择选择的板块列表
     * @return
     */
    @GetMapping("/loadBoard4Post")
    public Result loadBoard4Post(){
        return forumService.loadBoard4Post();
    }


    /**
     * 发布文章
     * @param postForumArticleDto
     * @return
     */
    @PostMapping("/postArticle")
    @GlobalInterceptor(checkParam = true)
    public Result postArticle(@ParamCheck(required = true) PostForumArticleDto postForumArticleDto){
        return forumService.postArticle(postForumArticleDto);
    }


    /**
     * 修改文章
     * @param updateForumArticleDto
     * @return
     */
    @PostMapping("/updateArticle")
    @GlobalInterceptor(checkParam = true)
    public Result updateArticle(@ParamCheck(required = true)UpdateForumArticleDto updateForumArticleDto){

        return forumService.updateArticle(updateForumArticleDto);

    }


    @GetMapping("/search")
    public Result search(@RequestParam(name = "keyword") String keyword,
                         @RequestParam(required = false,defaultValue = "1") Integer pageNo,
                         @RequestParam(required = false,defaultValue = "20") Integer pageSize
                         ){
        return forumService.search(keyword,pageNo,pageSize);
    }



}
