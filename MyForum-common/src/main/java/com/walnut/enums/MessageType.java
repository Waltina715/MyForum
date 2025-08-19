package com.walnut.enums;

/**
 * @Author walnut
 * @Date 2025/8/8 19:11
 */
public enum MessageType {

    SYSTEM_MESSAGE(0, "系统消息"),
    COMMENT(1, "评论"),
    ARTICLE_LIKE(2, "文章点赞"),
    COMMENT_LIKE(3, "评论点赞"),
    ATTACHMENT_DOWNLOAD(4, "附件下载");

    public static MessageType getByCode(int code) {
        MessageType[] values = MessageType.values();
        for (MessageType value : values) {
            if (value.getStatus() == code){
                return value;
            }
        }
        return null;
    }

    MessageType(Integer status, String desc) {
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
