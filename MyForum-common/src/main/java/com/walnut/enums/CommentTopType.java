package com.walnut.enums;

/**
 * @Author walnut
 * @Date 2025/8/7 1:30
 */
public enum CommentTopType {

    NO_TOP(0,"未置顶"),
    TOP(1,"置顶");

    CommentTopType(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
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
