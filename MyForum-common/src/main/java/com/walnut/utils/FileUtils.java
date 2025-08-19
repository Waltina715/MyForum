package com.walnut.utils;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import com.alibaba.druid.support.monitor.annotation.MTable;
import com.walnut.enums.FileSaveFolder;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * @Author walnut
 * @Date 2025/8/5 18:41
 */
public class FileUtils {


    /**
     * 获取文件后缀，如果为fileName为空，或者没有后缀，就返回""
     * @param fileName
     * @return
     */
    public static String getFileSuffix(String fileName){
        int i = fileName.lastIndexOf(".");
        if(i==-1){
            return "";
        }else{
            return fileName.substring(i);
        }
    }


    /**
     *
     * @param file 文件流
     * @param projectFolderPath 项目目录
     * @param folderType 枚举类型，具体类型目录
     * @param fileSuffix 文件后缀（带上.）
     * @return 相对路径（每个种类下方的路径）
     */
    public static String saveFile(MultipartFile file,String projectFolderPath,FileSaveFolder folderType,String fileSuffix) throws IOException {


        //将文件写入本地
        //首先获取新的名字
        String filename = UUID.randomUUID().toString() + fileSuffix;
        //获取到需要保存到的地方
        //项目根目录projectFolderPath


        //获取文件存放目录
        String folder = folderType.getFolder();

        //首先判断是什么文件，头像不需要分年月日
        //并且头像是以用户id命名
        if(FileSaveFolder.AVATAR.equals(folderType)){
            filename = UserHolder.getUser().getUserId() + fileSuffix;
            Path path = Paths.get(projectFolderPath, folder);
            File file1 = path.toFile();
            if(!file1.exists()){
                file1.mkdirs();
            }
            file.transferTo(new File(file1,filename));
            return filename;
        }


        //获取当前年月日
        String[] split = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy:MM:dd"))
                .split(":");

        //构建文件夹路径
        Path pathFolder = Paths.get(projectFolderPath, folder, split[0], split[1], split[2]);
        File fileFolder = pathFolder.toFile();

        //在 Spring Boot 中，使用 MultipartFile的 transferTo(File dest)方法时，不会自动创建缺失的父目录（文件夹），但会自动创建目标文件本身
        if(!fileFolder.exists()){
            fileFolder.mkdirs();
        }

        //创建文件对象
        File file1 = new File(fileFolder, filename);
        //写入文件
        file.transferTo(file1);

        //获取相对路径
        String filePath = StrUtil.join("/",split,filename);
        return filePath;

    }



    public static boolean deleteFile(String projectFolderPath,String filePath,FileSaveFolder folderType) throws IOException {

        File file = Paths.get(projectFolderPath, folderType.getFolder(), filePath).toFile();
        return file.delete();
    }

}
