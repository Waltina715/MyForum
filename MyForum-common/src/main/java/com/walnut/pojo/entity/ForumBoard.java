package com.walnut.pojo.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Author walnut
 * @Date 2025/8/4 16:44
 */


/**
 * 文章板块信息实体类
 */
@TableName("forum_board")
@Data
public class ForumBoard {

    /**
     * 板块ID（自增主键）
     */
    @TableId(value = "board_id", type = IdType.AUTO)
    private Integer boardId;

    /**
     * 父级板块ID
     */
    @TableField("p_board_id")
    private Integer pBoardId;

    /**
     * 板块名
     */
    @TableField("board_name")
    private String boardName;

    /**
     * 封面路径
     */
    private String cover;

    /**
     * 板块描述
     */
    @TableField("board_desc")
    private String boardDesc;

    /**
     * 排序值
     */
    private Integer sort;

    /**
     * 发帖权限类型（0:只允许管理员发帖 1:任何人可以发帖）
     */
    @TableField("post_type")
    private Integer postType;

}