package com.walnut.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author walnut
 * @Date 2025/8/5 1:24
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoadCommentDto {

    /**
     * 文章id
     */
    private String articleId;

    /**
     * 排序类型，0:根据火热程度排序 1:根据时间倒序排，默认为0
     */
    private Integer orderType = 0;

    /**
     * 页码，默认为1
     */
    private Integer pageNo = 1;

    /**
     * 每页条数，默认为20
     */
    private Integer pageSize = 20;
}
