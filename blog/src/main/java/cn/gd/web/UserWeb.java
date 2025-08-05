package cn.gd.web;

import cn.gd.dao.UserDao;
import cn.gd.po.User;
import cn.gd.po.UserInfoVo;
import cn.gd.util.AppHttpCodeEnum;
import cn.gd.util.ResponseResult;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@RequestMapping("/user")
@RestController
public class UserWeb {

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private UserDao userDao;


    /**
     * 根据用户Token获取用户信息
     * 此方法首先从HTTP请求中提取Token，然后从Redis中获取与该Token关联的用户信息
     * 如果找到用户信息，则将其转换为UserInfoVo对象，并返回给客户端
     *
     * @param request HttpServletRequest对象，用于获取请求头中的Token
     * @return 返回包含用户信息的ResponseResult对象，如果未找到用户信息，则返回相应的错误信息
     */
    @GetMapping("/userInfo")
    public ResponseResult userInfo(HttpServletRequest request) {
        // 从请求头中获取Token
        String token = request.getHeader("Token");
        // 从Redis中获取与Token关联的用户信息
        String o = (String) redisTemplate.opsForValue().get("bloglogin:" + token);
        // 将获取到的用户信息字符串转换为User对象
        User user = JSON.parseObject(o, User.class);
        // 创建一个UserInfoVo对象用于存储用户信息
        UserInfoVo userInfoVo = new UserInfoVo();
        // 将User对象的属性复制到UserInfoVo对象中
        BeanUtils.copyProperties(user, userInfoVo);
        // 返回包含用户信息的响应结果
        return ResponseResult.okResult(userInfoVo);
    }

    @PutMapping("/userInfo")
    public ResponseResult updateUserInfo(@RequestBody User user, HttpServletRequest request) {
        // 设置用户信息的更新时间
        user.setUpdateTime(new Date());
        // 调用用户数据访问对象的方法更新数据库中的用户信息
        userDao.updata(user);

        // 从请求头中获取Token
        String token = request.getHeader("Token");
        // 从Redis中获取缓存的用户信息
        String o = (String) redisTemplate.opsForValue().get("bloglogin:" + token);
        // 将缓存的用户信息字符串转换为User对象
        User user1 = JSON.parseObject(o, User.class);
        // 更新缓存用户信息的更新时间
        user1.setUpdateTime(new Date());
        // 同步更新用户昵称、性别、头像等信息
        user1.setNickName(user.getNickName());
        user1.setSex(user.getSex());
        user1.setAvatar(user.getAvatar());
        // 将更新后的用户信息重新存入Redis缓存
        redisTemplate.opsForValue().set("bloglogin:" + token, JSON.toJSONString(user1));

        // 返回更新用户信息成功的响应结果
        return ResponseResult.okResult();
    }

    /**
     * 用户注册接口
     * @param user 用户信息对象，包含用户名、昵称、邮箱、密码等信息
     * @return ResponseResult 注册结果，成功返回OK，失败返回相应错误码
     */
    @RequestMapping("/register")
    public ResponseResult register(@RequestBody User user) {
        // 验证必填字段
        if (!StringUtils.hasText(user.getUserName())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.REQUIRE_USERNAME);
        }
        if (!StringUtils.hasText(user.getNickName())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.REQUIRE_USERNAME);
        }
        if (!StringUtils.hasText(user.getEmail())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.REQUIRE_USERNAME);
        }
        if (!StringUtils.hasText(user.getPassword())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.REQUIRE_USERNAME);
        }

        // 密码加密处理
        String pass = DigestUtils.md5DigestAsHex(user.getPassword().getBytes());
        user.setPassword(pass);

        // 设置用户默认信息
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        user.setDelFlag(0);
        user.setStatus("0");
        user.setType("0");

        userDao.register(user);

        return ResponseResult.okResult();

    }

}