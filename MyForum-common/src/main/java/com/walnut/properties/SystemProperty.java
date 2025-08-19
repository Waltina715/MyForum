package com.walnut.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * @Author walnut
 * @Date 2025/8/3 22:27
 */

@Data
@Component
@ConfigurationProperties(prefix = "admin")
public class SystemProperty {

    private List<String> adminEmailList;

    @Value("${project.folder}")
    private String projectFolderPath;

    @Value("${admin.emails}")
    private void convert(String emails){
        String[] split = emails.split(",");
        this.adminEmailList = Arrays.asList(split);
    }

}
