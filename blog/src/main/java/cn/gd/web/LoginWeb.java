package cn.gd.web;

import cn.gd.dao.UserDao;
import cn.gd.interceptor.UserLoginAuthInterceptor;
import cn.gd.po.User;
import cn.gd.po.UserInfoVo;
import cn.gd.util.AppHttpCodeEnum;
import cn.gd.util.ResponseResult;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping
public class LoginWeb {

    @Autowired
    private UserDao userDao;

    @Autowired
    private RedisTemplate redisTemplate;


    @RequestMapping("/login")
    public ResponseResult login (@RequestBody User user){
        User user1 = userDao.login(user.getUserName());
        if(user1 == null){
            ResponseResult result = new ResponseResult();
            result.setCode(AppHttpCodeEnum.LOGIN_ERROR.getCode());
            result.setMsg(AppHttpCodeEnum.LOGIN_ERROR.getMsg());
            return  result;
        }

        String pass = DigestUtils.md5DigestAsHex(user.getPassword().getBytes());
        if(!user1.getPassword().equals(pass)){
            ResponseResult result = new ResponseResult();
            result.setCode(AppHttpCodeEnum.LOGIN_ERROR.getCode());
            result.setMsg(AppHttpCodeEnum.LOGIN_ERROR.getMsg());
            return  result;
        }

        String token = UUID.randomUUID().toString().replaceAll("-","");

        redisTemplate.opsForValue().set("bloglogin:" + token, JSON.toJSONString(user1));

        ResponseResult result = new ResponseResult();
        result.setCode(AppHttpCodeEnum.SUCCESS.getCode());
        result.setMsg(AppHttpCodeEnum.SUCCESS.getMsg());

        UserInfoVo userInfoVo = new UserInfoVo();
        userInfoVo.setId(user1.getId());
        userInfoVo.setNickName(user1.getNickName());
        userInfoVo.setAvatar(user1.getAvatar());
        userInfoVo.setSex(user1.getSex());
        userInfoVo.setEmail(user1.getEmail());
        // 构建返回的map，包含token和用户信息
        Map<String, String> map = new HashMap<>();
        map.put("token", token);
        map.put("userInfo", JSON.toJSONString(userInfoVo));
        result.setData(map);

        return result;


    }

    // 映射到/logout的请求，处理用户登出逻辑
    @RequestMapping("/logout")
    public ResponseResult logout(HttpServletRequest request) {
        // 从请求头中获取Token
        String token = request.getHeader("Token");
        // 1,删除redis中的用户信息
        // 解释：为了实现用户登出，需要从Redis中移除与Token关联的用户信息
        redisTemplate.delete("bloglogin:" + token);
        // 2,返回结果
        // 解释：创建一个ResponseResult对象，用于向客户端返回登出操作的结果
        ResponseResult result = new ResponseResult();
        // 设置返回结果的状态码和消息，表示操作成功
        result.setCode(AppHttpCodeEnum.SUCCESS.getCode());
        result.setMsg(AppHttpCodeEnum.SUCCESS.getMsg());
        // 返回结果对象
        return result;
    }


}
