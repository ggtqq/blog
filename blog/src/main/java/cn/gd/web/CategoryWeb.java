package cn.gd.web;

import cn.gd.dao.ArticleDao;
import cn.gd.dao.CategoryDao;
import cn.gd.po.Article;
import cn.gd.po.Category;
import cn.gd.util.AppHttpCodeEnum;
import cn.gd.util.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("/category")
@RestController
public class CategoryWeb {


    @Autowired
    private CategoryDao categoryDao;
    @Autowired
    private ArticleDao articleDao;

    @RequestMapping("/getCategoryList")
    public ResponseResult list(){
        List<Integer> ids = articleDao.getCategoryIds();

        String sql="";
        for (int i = 0; i < ids.size(); i++) {
             if(i==ids.size()-1){
                 sql+=ids.get(i);
                 break;
             }
             sql+=ids.get(i)+",";

        }
        List<Category> names = categoryDao.listCategoryName(sql);

        ResponseResult result = new ResponseResult();
        result.setCode(AppHttpCodeEnum.SUCCESS.getCode());
        result.setMsg(AppHttpCodeEnum.SUCCESS.getMsg());
        result.setData(names);

        return result;
    }


}
