package com.walnut.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author walnut
 * @Date 2025/8/8 21:58
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserMessageCountVo {

    /**
     * 总数
     */
    private Integer total;

    /**
     * 系统消息数
     */
    private Integer sys;
    /**
     * 评论消息数
     */
    private Integer reply;
    /**
     * 文章点赞数
     */
    private Integer likePost;
    /**
     * 评论点赞数
     */
    private Integer likeComment;

}
