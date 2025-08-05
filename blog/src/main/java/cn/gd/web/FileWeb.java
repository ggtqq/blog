package cn.gd.web;

import cn.gd.util.QiniuyunUtil;
import cn.gd.util.ResponseResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;


@RequestMapping
@RestController
public class FileWeb {


    /**
     * 处理文件上传请求
     *
     * @param img 待上传的图片文件
     * @return 返回上传结果信息
     */
    @RequestMapping("/upload")
    public ResponseResult upload(MultipartFile img) {
        // 定义变量以存储上传后的文件名
        String name = null;
        try {
            // 调用七牛云工具类进行文件上传，并获取上传后的文件名
            name = QiniuyunUtil.upload(img.getBytes());
        } catch (Exception e) {
            // 异常处理：打印异常信息，通常这里可以记录日志或进行其他错误处理
            e.printStackTrace();
        }

        // 创建响应结果对象
        ResponseResult result = new ResponseResult();
        // 设置响应状态码，200通常表示成功
        result.setCode(200);
        // 设置响应消息，表示上传成功
        result.setMsg("上传成功");
        // 设置上传后的文件名作为响应数据
        result.setData(name);
        // 返回响应结果
        return result;
    }

}