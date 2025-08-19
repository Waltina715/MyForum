package com.walnut.enums;

/**
 * @Author walnut
 * @Date 2025/8/5 19:02
 */
public enum FileSaveFolder {

    IMAGE("file/image/","评论和文章图片保存位置"),
    AVATAR("file/avatar/","头像保存位置"),
    ATTACHMENT("file/attachment/","附件保存位置"),
    COVER("file/cover","文件封面保存位置");

    private String folder;
    private String desc;

    FileSaveFolder(String folder, String desc) {
        this.folder = folder;
        this.desc = desc;
    }
    public String getFolder() {
        return folder;
    }

    public String getDesc() {
        return desc;
    }

}
