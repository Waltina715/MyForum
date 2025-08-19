package com.walnut.pojo.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
/**
 * @Author walnut
 * @Date 2025/8/4 17:42
 * @说明 文章信息实体类
 */

@Data
@TableName("forum_article")
public class ForumArticle {

    /**
     * 文章ID
     */
    @TableId(value = "article_id", type = IdType.ASSIGN_ID)
    private String articleId;

    /**
     * 板块ID
     */
    @TableField("board_id")
    private Integer boardId;

    /**
     * 板块名称
     */
    @TableField("board_name")
    private String boardName;

    /**
     * 父级板块ID
     */
    @TableField("p_board_id")
    private Integer pBoardId;

    /**
     * 父板块名称
     */
    @TableField("p_board_name")
    private String pBoardName;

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
     * 最后登录ip地址
     */
    @TableField("user_ip_address")
    private String userIpAddress;

    /**
     * 标题
     */
    private String title;

    /**
     * 封面
     */
    private String cover;

    /**
     * 内容
     */
    private String content;

    /**
     * markdown内容
     */
    @TableField("markdown_content")
    private String markdownContent;

    /**
     * 编辑器类型（0:富文本编辑器 1:markdown编辑器）
     */
    @TableField("editor_type")
    private Integer editorType;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 发布时间
     */
    @TableField("post_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime postTime;

    /**
     * 最后更新时间（自动更新）
     */
    @TableField("last_update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastUpdateTime;

    /**
     * 阅读数量
     */
    @TableField("read_count")
    private Integer readCount = 0;

    /**
     * 点赞数
     */
    @TableField("good_count")
    private Integer goodCount = 0;

    /**
     * 评论数
     */
    @TableField("comment_count")
    private Integer commentCount = 0;

    /**
     * 置顶类型（0未置顶 1:已置顶）
     */
    @TableField("top_type")
    private Integer topType = 0;

    /**
     * 附件类型（0:没有附件 1:有附件）
     */
    @TableField("attachment_type")
    private Integer attachmentType;

    /**
     * 状态（-1已删除 0:待审核 1:已审核）
     */
    private Integer status;
}
