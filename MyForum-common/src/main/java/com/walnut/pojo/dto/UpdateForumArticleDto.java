package com.walnut.pojo.dto;

import com.walnut.annotation.ParamCheck;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author walnut
 * @Date 2025/8/7 19:32
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateForumArticleDto {


    /**
     * 封面文件流
     */
    private MultipartFile cover;

    /**
     * 附件文件流
     */
    private MultipartFile[] attachment;

    /**
     * 文章ID
     */

    @ParamCheck(required = true,notNull = true)
    private String articleId;

    /**
     * 板块ID
     */
    @ParamCheck(required = true,notNull = true)
    private Integer boardId;


    /**
     * 父级板块ID
     */
    @ParamCheck(required = true,notNull = true)
    private Integer pBoardId;


    /**
     * 标题
     */
    @ParamCheck(required = true,notNull = true)
    private String title;


    /**
     * 内容
     */
    @ParamCheck(required = true,notNull = true)
    private String content;

    /**
     * markdown内容
     */
    private String markdownContent;

    /**
     * 编辑器类型（0:富文本编辑器 1:markdown编辑器）
     */
    @ParamCheck(required = true,notNull = true)
    private Integer editorType;

    /**
     * 摘要
     */
    @ParamCheck(required=true,min = -1,max=200,notNull=true)
    private String summary;

    /**
     * 是否有附件，0没有附件 1有附件
     */
    @ParamCheck(required = true,notNull = true)
    private Integer attachmentType;


    /**
     * 如果有以前的附件，里面就存附件的id
     */
    private String[] attachmentIds;
}
