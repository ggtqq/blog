package cn.gd.util;

import com.google.gson.Gson;
import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.storage.model.DefaultPutRet;
import com.qiniu.util.Auth;

import java.io.UnsupportedEncodingException;


public class QiniuyunUtil {

    private static String accessKey = "wvnQVscy7O3IGBixa4V9A1NQpfuT6yPrjaxSCtuJ";
    private static String secretKey = "IRpNOLdQ66skSGZdeIzC3MuxGErD8Vcg11cCqg0P";
    private static String bucket = "hgd001";
    private static String url = "http://sztwe7rqh.hb-bkt.clouddn.com/";


    public static String upload(byte[] bytes) {
        String keyname = null;
        //构造一个带指定 Region 对象的配置类
        Configuration cfg = Configuration.create(Region.huabei());
        cfg.resumableUploadAPIVersion = Configuration.ResumableUploadAPIVersion.V2;// 指定分片上传版本
        //...其他参数参考类注释
        UploadManager uploadManager = new UploadManager(cfg);
        //...生成上传凭证，然后准备上传

        //默认不指定key的情况下，以文件内容的hash值作为文件名
        String key = null;
        try {
            byte[] uploadBytes = bytes;
            Auth auth = Auth.create(accessKey, secretKey);
            String upToken = auth.uploadToken(bucket);
            try {
                Response response = uploadManager.put(uploadBytes, key, upToken);
                //解析上传成功的结果
                DefaultPutRet putRet = new Gson().fromJson(response.bodyString(), DefaultPutRet.class);
                keyname = putRet.key;

            } catch (QiniuException ex) {
                ex.printStackTrace();
                if (ex.response != null) {
                    System.err.println(ex.response);
                    try {
                        String body = ex.response.toString();
                        System.err.println(body);
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception ex) {
            //ignore
        }
        return url + keyname;
    }
}