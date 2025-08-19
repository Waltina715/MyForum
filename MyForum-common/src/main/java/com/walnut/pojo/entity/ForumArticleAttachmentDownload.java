package com.walnut.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


/**
 * @Author walnut
 * @Date 2025/8/5 1:02
 * @说明 用户附件下载记录实体类
 */
@Data
@TableName("forum_article_attachment_download")
public class ForumArticleAttachmentDownload {

    /**
     * 文件ID（联合主键）
     */
    @TableField(value = "file_id") // 注意：联合主键的特殊处理
    private String fileId;

    /**
     * 用户ID（联合主键）
     */
    @TableField(value = "user_id") // 注意：联合主键的特殊处理
    private Long userId;

    /**
     * 文章ID
     */
    @TableField("article_id")
    private String articleId;

    /**
     * 文件下载次数
     */
    @TableField("download_count")
    private Integer downloadCount = 1;
}