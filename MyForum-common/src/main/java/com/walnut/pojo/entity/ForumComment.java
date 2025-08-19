package com.walnut.pojo.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author walnut
 * @Date 2025/8/4 22:19
 * @说明 评论实体类
 */


@Data
@TableName("forum_comment")
public class ForumComment {

    /**
     * 评论ID（自增主键）
     */
    @TableId(value = "comment_id", type = IdType.AUTO)
    private Integer commentId;

    /**
     * 父级评论ID
     */
    @TableField("p_comment_id")
    private Integer pCommentId;

    /**
     * 文章ID
     */
    @TableField("article_id")
    private String articleId;

    /**
     * 回复内容
     */
    private String content;

    /**
     * 图片路径
     */
    @TableField("img_path")
    private String imgPath;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 昵称
     */
    @TableField("nick_name")
    private String nickName;

    /**
     * 用户ip地址
     */
    @TableField("user_ip_address")
    private String userIpAddress;

    /**
     * 回复人ID
     */
    @TableField("reply_user_id")
    private Long replyUserId;

    /**
     * 回复人昵称
     */
    @TableField("reply_nick_name")
    private String replyNickName;

    /**
     * 置顶类型（0:未置顶 1:置顶）
     */
    @TableField("top_type")
    private Integer topType = 0;

    /**
     * 发布时间
     */
    @TableField("post_time")
    private LocalDateTime postTime;

    /**
     * 点赞数量
     */
    @TableField("good_count")
    private Integer goodCount = 0;

    /**
     * 状态（0:待审核 1:已审核）
     */
    private Integer status;
}