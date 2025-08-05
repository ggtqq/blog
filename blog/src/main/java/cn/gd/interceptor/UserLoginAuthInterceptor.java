package cn.gd.interceptor;


import cn.gd.po.User;
import cn.gd.util.AppHttpCodeEnum;
import cn.gd.util.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class UserLoginAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private RedisTemplate redisTemplate;



    /**
     * 在请求处理之前进行拦截处理
     *
     * @param request  请求对象，包含请求的相关信息
     * @param response 响应对象，用于向客户端返回数据
     * @param handler  请求处理方法对象
     * @return boolean 返回值决定是否继续执行其他拦截器和请求处理方法
     * @throws Exception 可能抛出的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行 OPTIONS (预请求)请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        // 从请求头中获取Token
        String token = request.getHeader("Token");
        if (token == null || token.isEmpty()) {
            // 返回错误信息，提示用户需要登录
            ResponseResult result = ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            renderString(response, JSON.toJSONString(result));
            return false;
        }
        // 从Redis中获取用户信息
        String userJson = (String) redisTemplate.opsForValue().get("bloglogin:" + token);
        if (userJson == null || userJson.isEmpty()) {
            // 登录过期，返回错误信息，提示用户登录过期
            ResponseResult result = ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
            renderString(response, JSON.toJSONString(result));
            return false;
        }

        // 将用户信息设置到请求属性中，以便后续处理方法使用
        request.setAttribute("user", JSON.parseObject(userJson, User.class));

        // 拦截处理完成，继续执行其他拦截器和请求处理方法
        return true;
    }


    public  void renderString(HttpServletResponse response, String string) {
        try {
            response.setStatus(200);
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            response.getWriter().print(string);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }
}