package com.walnut.pojo.vo;

import com.walnut.pojo.entity.ForumArticle;
import com.walnut.pojo.entity.ForumArticleAttachment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author walnut
 * @Date 2025/8/4 22:22
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForumArticleDetailVo {

    private ForumArticle forumArticle;
    private List<ForumArticleAttachment> attachment;
    private Boolean haveLike;//用户是否点赞

}
