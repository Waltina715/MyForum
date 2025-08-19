package com.walnut.pojo.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author walnut
 * @Date 2025/8/4 16:47
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForumBoardVo {

    /**
     * 板块ID（自增主键）
     */
    private Integer boardId;

    /**
     * 父级板块ID
     */
    private Integer pBoardId;

    /**
     * 板块名
     */
    private String boardName;

    /**
     * 封面路径
     */
    private String cover;

    /**
     * 板块描述
     */
    private String boardDesc;

    /**
     * 排序值
     */
    private Integer sort;

    /**
     * 发帖权限类型（0:只允许管理员发帖 1:任何人可以发帖）
     */
    private Integer postType;

    /**
     * 子模块
     */
    private List<ForumBoardVo> children;
}
