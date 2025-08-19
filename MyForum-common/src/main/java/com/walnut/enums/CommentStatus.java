package com.walnut.enums;

/**
 * @Author walnut
 * @Date 2025/8/7 1:30
 */
public enum CommentStatus {

    NO_VERIFY(0,"待审核"),
    VERIFY(1,"已审核");

    CommentStatus(Integer status, String desc) {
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
