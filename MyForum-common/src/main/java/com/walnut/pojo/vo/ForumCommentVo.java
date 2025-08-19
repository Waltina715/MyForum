package com.walnut.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author walnut
 * @Date 2025/8/5 1:26
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForumCommentVo {

    /**
     * 评论ID（自增主键）
     */
    private Integer commentId;

    /**
     * 父级评论ID
     */
    private Integer pCommentId;

    /**
     * 文章ID
     */
    private String articleId;

    /**
     * 回复内容
     */
    private String content;

    /**
     * 图片路径
     */
    private String imgPath;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 用户ip地址
     */
    private String userIpAddress;

    /**
     * 回复人ID
     */
    private String replyUserId;

    /**
     * 回复人昵称
     */
    private String replyNickName;

    /**
     * 置顶类型（0:未置顶 1:置顶）
     */
    private Integer topType = 0;

    /**
     * 发布时间
     */
    private LocalDateTime postTime;

    /**
     * 点赞数量
     */
    private Integer goodCount = 0;

    /**
     * 状态（0:待审核 1:已审核）
     */
    private Integer status;

    /**
     * 是否点赞，0或null未点赞 1:已点赞
     */
    private Integer likeType;

    /**
     * 子评论
     */
    private List<ForumCommentVo> children;

}
