package cn.gd.web;

import cn.gd.dao.CommentDao;
import cn.gd.dao.UserDao;
import cn.gd.po.Comment;
import cn.gd.po.CommentVo;
import cn.gd.po.User;
import cn.gd.util.AppHttpCodeEnum;
import cn.gd.util.ResponseResult;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@RequestMapping("/comment")
@RestController

public class CommentWeb {


    @Autowired
    private CommentDao commentDao;
    @Autowired
    private UserDao userDao;

    @Autowired
    private RedisTemplate redisTemplate;


    @RequestMapping("/commentList")
    public ResponseResult commentList(long articleId,Integer pageNum,Integer pageSize){
        List<Comment> comments = commentDao.list(articleId,(pageNum-1)*pageSize,pageSize);
        List<CommentVo> commentVos = toCommentVoList(comments);

        List<Comment> commentsNotRoot = commentDao.listNOtRoot(articleId);
        List<CommentVo> commentVosNotRoot = toCommentVoList(commentsNotRoot);
        for (CommentVo commentVo: commentVos){
            commentVo.setChildren(new ArrayList<>());
            for(CommentVo commentVoNotRoot: commentVosNotRoot){
                if(commentVo.getId().equals(commentVoNotRoot.getRootId())){
                    commentVo.getChildren().add(commentVoNotRoot);
                }
            }
        }

        Integer count = commentDao.count(articleId);

        Map<String, Object>map = new HashMap<>();
        map.put("rows", commentVos);
        map.put("total", count);

        ResponseResult result = new ResponseResult();
        result.setData(map);
        result.setCode(AppHttpCodeEnum.SUCCESS.getCode());
        result.setMsg(AppHttpCodeEnum.SUCCESS.getMsg());

        return result;

    }

    private List<CommentVo> toCommentVoList(List<Comment> comments){
        List<CommentVo> list = new ArrayList<>();
        for(Comment comment: comments){
            CommentVo commentVo = new CommentVo();
            BeanUtils.copyProperties(comment, commentVo);
            if(comment.getRootId()!= -1){
                String name = userDao.byId(comment.getToCommentUserId());
                commentVo.setToCommentUserName(name);
            }
            commentVo.setUsername(userDao.byId(comment.getCreateBy()));
            list.add(commentVo);
        }
        return list;
    }

    @RequestMapping
    public ResponseResult addComment(@RequestBody Comment comment, HttpServletRequest request) {
        // 获取请求头中的Token信息，用于验证用户登录状态
        String token = request.getHeader("Token");

        // 从Redis中获取登录状态对应的用户信息

        String o = (String) redisTemplate.opsForValue().get("bloglogin:" + token);

        // 将获取到的用户信息转换为User对象，用于后续操作
        User user = JSON.parseObject(o, User.class);

        // 设置评论的创建者ID
        comment.setCreateBy(user.getId());
        // 设置评论的创建时间
        comment.setCreateTime(new Date());
        // 设置评论的更新者ID
        comment.setUpdateBy(user.getId());
        // 设置评论的更新时间
        comment.setUpdateTime(new Date());
        // 设置评论的删除标志位为0，表示未删除
        comment.setDelFlag(0);

        // 调用Dao层方法，将评论信息插入数据库
        commentDao.insert(comment);

        // 返回操作成功的结果
        return ResponseResult.okResult();
    }
}
