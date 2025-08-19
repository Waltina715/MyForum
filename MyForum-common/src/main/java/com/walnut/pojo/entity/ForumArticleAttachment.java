package com.walnut.pojo.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
/**
 * @Author walnut
 * @Date 2025/8/4 22:18
 * @说明 文件信息实体类
 */




@Data
@TableName("forum_article_attachment")
public class ForumArticleAttachment {

    /**
     * 文件ID（主键）
     */
    @TableId(value = "file_id", type = IdType.ASSIGN_ID)
    private String fileId;

    /**
     * 文章ID
     */
    @TableField("article_id")
    private String articleId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 文件大小（单位：字节）
     */
    @TableField("file_size")
    private Long fileSize;

    /**
     * 文件名称
     */
    @TableField("file_name")
    private String fileName;

    /**
     * 下载次数
     */
    @TableField("download_count")
    private Integer downloadCount;

    /**
     * 文件路径
     */
    @TableField("file_path")
    private String filePath;

    /**
     * 文件类型（可自定义，如：0-图片 1-文档 2-压缩包等）
     */
    @TableField("file_type")
    private Integer fileType;

    /**
     * 下载所需积分
     */
    private Integer integral;
}