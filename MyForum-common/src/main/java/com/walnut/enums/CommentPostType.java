package com.walnut.enums;

/**
 * @Author walnut
 * @Date 2025/8/7 1:30
 */
public enum CommentPostType {

    ADMIN_POST(0,"只允许管理员发帖"),
    NO_ADMIN_POST(1,"任何人可以发帖");


    CommentPostType(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public static CommentPostType getCommentPostType(Integer status) {
        for (CommentPostType type : CommentPostType.values()) {
            if (type.status == status) {
                return type;
            }
        }
        return null;
    }

    private Integer status;
    private String desc;

    public Integer getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

}
