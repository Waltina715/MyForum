package com.walnut.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.walnut.constent.RedisConstant;
import com.walnut.enums.MessageType;
import com.walnut.exception.MyException;
import com.walnut.pojo.entity.*;
import com.walnut.pojo.result.PageResult;
import com.walnut.pojo.result.Result;
import com.walnut.pojo.vo.UserCenterInfoVo;
import com.walnut.pojo.vo.UserMessageCountVo;
import com.walnut.service.*;
import com.walnut.utils.UserHolder;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @Author walnut
 * @Date 2025/8/8 16:57
 */

@Service
public class UserCenterServiceImpl implements UserCenterService {

    @Resource
    private IUserInfoService userInfoService;

    @Resource
    private IForumArticleService forumArticleService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IForumCommentService forumCommentService;

    @Resource
    private IUserIntegralRecordService userIntegralRecordService;

    @Resource
    private IUserMessageService userMessageService;


    @Override
    public Result getUserInfo(String userId) {

        UserInfo userInfo = userInfoService.getById(userId);
        if(userInfo == null){
            throw new MyException("用户不存在");
        }

        UserCenterInfoVo userCenterInfoVo = new UserCenterInfoVo();
        BeanUtil.copyProperties(userInfo,userCenterInfoVo);

        //查询用户发帖数
        List<ForumArticle> articleList = forumArticleService.query()
                .eq("user_id", userId)
                .select("article_id")
                .list();
        userCenterInfoVo.setPostCount(articleList.size());

        //获取到发布帖子的总获赞数
        int articleLikeCount = 0;
        for (ForumArticle article : articleList) {
            Long size = stringRedisTemplate.opsForSet().size(RedisConstant.ARTICLE_GOOD_KEY + article.getArticleId());
            if (size != null){
                articleLikeCount += size;
            }
        }
        userCenterInfoVo.setLikeCount(articleLikeCount);


        //获取用户获取赞数
        List<ForumComment> forumCommentList = forumCommentService.query()
                .eq("user_id", userId)
                .select("comment_id")
                .list();
        int commentLikeCount = 0;
        for (ForumComment comment : forumCommentList) {
            Long size = stringRedisTemplate.opsForSet().size(RedisConstant.COMMENT_GOOD_KEY + comment.getCommentId());
            if (size != null) {
                commentLikeCount += size;
            }
        }
        userCenterInfoVo.setLikeCount(commentLikeCount);

        return Result.success(userCenterInfoVo);

    }

    @Override
    public Result loadUserIntegralRecord(Integer pageNo,Integer pageSize,LocalDateTime createTimeStart, LocalDateTime createTimeEnd) {

        //获取用户id
        Long userId = UserHolder.getUser().getUserId();

        if(pageNo == null || pageNo < 1){
            pageNo = 1;
        }
        if(pageSize == null || pageSize < 1){
            pageSize = 20;
        }

        //根据id查询记录
        Page<UserIntegralRecord> page = userIntegralRecordService.query()
                .eq("user_id", userId)
                .gt(createTimeStart != null, "create_time_start", createTimeStart)
                .lt(createTimeEnd != null, "create_time_end", createTimeEnd)
                .page(new Page<>(pageNo, pageSize));

        PageResult pr = new PageResult();
        pr.setPageNo(pageNo);
        pr.setPageSize(pageSize);
        pr.setTotalCount(page.getTotal());
        pr.setList(page.getRecords());
        pr.setPageTotal(page.getRecords().size());

        return Result.success(pr);

    }

    @Override
    public Result getMessageCount() {

        Long userId = UserHolder.getUser().getUserId();

        //根据用户id查询未读消息数，同时要按消息数分组
        QueryWrapper<UserMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("message_type", "COUNT(1) AS type_count");
        queryWrapper.eq("received_user_id", userId);
        queryWrapper.eq("status", 1);
        queryWrapper.groupBy("message_type");

        List<Map<String, Object>> maps = userMessageService.listMaps(queryWrapper);


        UserMessageCountVo userMessageCountVo = new UserMessageCountVo();

        int total = 0;
        for (Map<String, Object> map : maps) {
            Integer code = (Integer) map.get("message_type");
            Object o = map.get("type_count");
            int count = 0;
            if(o instanceof Integer){
                count = (int) o;
            }else if(o instanceof Long){
                count = ((Long) o).intValue();
            }

            MessageType type = MessageType.getByCode(code);
            total += count;
            if(type != null){
                switch (type){
                    case SYSTEM_MESSAGE:
                        userMessageCountVo.setSys(count);
                        break;
                    case COMMENT:
                        userMessageCountVo.setLikeComment(count);
                        break;
                    case ARTICLE_LIKE:
                        userMessageCountVo.setLikePost(count);
                        break;
                    case COMMENT_LIKE:
                        userMessageCountVo.setLikeComment(count);
                        break;
                }
            }
        }

        userMessageCountVo.setTotal(total);
        return Result.success(userMessageCountVo);

    }

    @Override
    public Result loadMessageList(Integer code, Integer pageNo, Integer pageSize) {

        //获取用户id
        Long userId = UserHolder.getUser().getUserId();

        if(pageNo == null || pageNo < 1){
            pageNo = 1;
        }
        if(pageSize == null || pageSize < 1){
            pageSize = 20;
        }

        Page<UserMessage> page = userMessageService.query()
                .eq("received_user_id", userId)
                .eq("message_type", code)
                .page(new Page<>(pageNo, pageSize));

        List<UserMessage> records = page.getRecords();

        PageResult pr = new PageResult();
        pr.setPageNo(pageNo);
        pr.setPageSize(pageSize);
        pr.setTotalCount(page.getTotal());
        pr.setList(records);
        pr.setPageTotal(records.size());

        //判断是不是第一页，如果是第一页，就设置该类型的message为已读
        //TODO 这里其实可以开启个异步任务来更新
        if(pageNo == 1){
            userMessageService.update()
                    .eq("received_user_id", userId)
                    .eq("message_type", code)
                    .set("status", 2)
                    .update();
        }

        return Result.success(pr);

    }
}
