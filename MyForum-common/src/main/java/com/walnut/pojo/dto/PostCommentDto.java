package com.walnut.pojo.dto;

import com.walnut.annotation.ParamCheck;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author walnut
 * @Date 2025/8/6 23:34
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostCommentDto {

    @ParamCheck(required = true,notNull = true)
    private String articleId;
    @ParamCheck(required = true,notNull = true)
    private Integer pCommentId;
    private String content;
    private MultipartFile image;
    private Long replyUserId;

}
