package com.walnut.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.walnut.mapper.ForumArticleMapper;
import com.walnut.pojo.entity.ForumArticle;
import com.walnut.service.IForumArticleService;
import org.springframework.stereotype.Service;

/**
 * @Author walnut
 * @Date 2025/8/4 21:08
 */
@Service
public class ForumArticleServiceImpl extends ServiceImpl<ForumArticleMapper, ForumArticle> implements IForumArticleService {
}
