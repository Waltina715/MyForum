package com.walnut.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.walnut.enums.CommentPostType;
import com.walnut.mapper.ForumBoardMapper;
import com.walnut.pojo.entity.ForumBoard;
import com.walnut.pojo.result.Result;
import com.walnut.pojo.vo.ForumBoardVo;
import com.walnut.service.IForumBoardService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author walnut
 * @Date 2025/8/4 16:46
 */
@Slf4j
@Service
public class ForumBoardServiceImpl extends ServiceImpl<ForumBoardMapper, ForumBoard> implements IForumBoardService{

    @Override
    public Result  loadBoard() {

        //首先查询全部模块
        List<ForumBoard> list = list();
        if(list == null || list.isEmpty()){
            log.warn("模块查询为空");
            return Result.success();
        }

        //转变为树型结构
        //最顶层的父模块的pid为0
        return Result.success(convert2Tree(list,0));
    }

    @Override
    public Result loadBoardPostNoAdmin() {

        //首先查询全部模块
        List<ForumBoard> list = query().eq("post_type", CommentPostType.NO_ADMIN_POST.getStatus())
                .list();
        if(list == null || list.isEmpty()){
            log.warn("模块查询为空");
            return Result.success();
        }
        //转变为树型结构
        //最顶层的父模块的pid为0
        return Result.success(convert2Tree(list,0));

    }

    private List<ForumBoardVo> convert2Tree(List<ForumBoard> list,Integer parentId){

        List<ForumBoardVo> listVo = new ArrayList<>();

        for (int i = 0; i < list.size(); i++) {
            ForumBoard forumBoard = list.get(i);
            Integer boardId = forumBoard.getBoardId();

            if (forumBoard.getPBoardId().equals(parentId)) {
                List<ForumBoardVo> children = convert2Tree(list, boardId);
                ForumBoardVo forumBoardVo = new ForumBoardVo();
                BeanUtil.copyProperties(forumBoard, forumBoardVo);
                forumBoardVo.setChildren(children);

                listVo.add(forumBoardVo);
            }
        }
        return listVo;

    }


}
