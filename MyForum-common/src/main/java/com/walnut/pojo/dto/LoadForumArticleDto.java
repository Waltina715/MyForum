package com.walnut.pojo.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author walnut
 * @Date 2025/8/4 21:11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoadForumArticleDto {


    private Integer boardId;

    /**
     * 父级板块ID
     */
    private Integer pBoardId;

    /**
     * 排序类型，0热门，1发布时间，2最新发布，默认为0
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
