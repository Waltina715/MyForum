package com.walnut.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.walnut.pojo.entity.ForumBoard;
import com.walnut.pojo.result.Result;

/**
 * @Author walnut
 * @Date 2025/8/4 16:46
 */
public interface IForumBoardService extends IService<ForumBoard> {
    Result loadBoard();

    Result loadBoardPostNoAdmin();
}
