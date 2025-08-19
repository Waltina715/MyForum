package com.walnut;

import com.walnut.enums.CommentStatus;
import com.walnut.pojo.entity.ForumArticle;
import com.walnut.properties.EmailProperty;
import com.walnut.properties.SystemProperty;
import com.walnut.service.IForumArticleService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @Author walnut
 * @Date 2025/8/2 23:38
 */

@SpringBootTest
public class testApplication {

    @Resource
    EmailProperty emailProperty;

    @Resource
    SystemProperty systemProperty;

    @Resource
    IForumArticleService forumArticleService;

    @Test
    public void test(){

//        ForumArticle forumArticle = forumArticleService.getById("7QdXp0FkOIyJAsG");
//        System.out.println(forumArticle);

        System.out.println("!111");


    }
}
