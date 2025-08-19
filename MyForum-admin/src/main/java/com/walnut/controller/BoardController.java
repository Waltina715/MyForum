package com.walnut.controller;

import com.walnut.pojo.result.Result;
import com.walnut.service.IForumBoardService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author walnut
 * @Date 2025/8/4 16:40
 */

@RestController
@RequestMapping("/board")
public class BoardController {

    @Resource
    private IForumBoardService forumBoardService;

    @GetMapping("/loadBoard")
    Result loadBoard(){
        return forumBoardService.loadBoard();
    }
}
