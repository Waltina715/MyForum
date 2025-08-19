package com.walnut.pojo.entity;

/**
 * @Author walnut
 * @Date 2025/8/8 17:42
 * @说明 用户消息实体类
 */
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;


@Data
@TableName("user_message")
public class UserMessage {


    /**
     * 自增ID（主键）
     */
    @TableId(value = "message_id", type = IdType.AUTO)
    private Integer messageId;


    /**
     * 接收人用户ID（bigint unsigned）
     */
    @TableField("received_user_id")
    private Long receivedUserId;

    /**
     * 文章ID（varchar(15)）
     */
    @TableField("article_id")
    private String articleId;

    /**
     * 文章标题（varchar(150)）
     */
    @TableField("article_title")
    private String articleTitle;

    /**
     * 评论ID
     */
    @TableField("comment_id")
    private Integer commentId;

    /**
     * 发送人用户ID（bigint unsigned）
     */
    @TableField("send_user_id")
    private Long sendUserId;

    /**
     * 发送人昵称（varchar(20)）
     */
    @TableField("send_nick_name")
    private String sendNickName;

    /**
     * 消息类型
     * 0:系统消息 1:评论 2:文章点赞 3:评论点赞 4:附件下载
     */
    @TableField("message_type")
    private Integer messageType;

    /**
     * 消息内容（varchar(1000)）
     */
    @TableField("message_content")
    private String messageContent;

    /**
     * 状态
     * 1:未读 2:已读
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
