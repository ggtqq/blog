package cn.gd.web;

import cn.gd.dao.ArticleDao;
import cn.gd.dao.CategoryDao;
import cn.gd.po.Article;
import cn.gd.po.Category;
import cn.gd.util.AppHttpCodeEnum;
import cn.gd.util.ResponseResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequestMapping("/article")
@RestController
public class ArticleWeb {
    @Autowired
    private ArticleDao articleDao;

    @Autowired
    private CategoryDao categoryDao;

    @Autowired
    private RedisTemplate redisTemplate;
    @RequestMapping("/hotArticleList")

    public ResponseResult hotArticleList() {
        List<Article> articles = articleDao.listArticle();
        ResponseResult result=new ResponseResult();
        result.setData( articles);
        result.setCode(AppHttpCodeEnum.SUCCESS.getCode());
        result.setMsg(AppHttpCodeEnum.SUCCESS.getMsg());
        return result;
    }

    @RequestMapping("/articleList")
    public ResponseResult articleList(Integer pageNum, Integer pageSize, Integer categoryId) {
        List<Article> articles = null;
        int count;
        // 根据categoryId判断是查询所有类别还是特定类别的文章
        if (categoryId == 0) {
            // 查询所有类别的文章
            articles = articleDao.articleList((pageNum - 1) * pageSize, pageSize);
            count = articleDao.getCount();
        } else {
            // 查询特定类别的文章
            articles = articleDao.articleListCategoryId((pageNum - 1) * pageSize, pageSize, categoryId);
            count = articleDao.getCountCategoryId(categoryId);
        }

        //查询所有分类
        List<Category> categories = categoryDao.list();
        // 为每篇文章设置类别名称
        for (Article article : articles) {
            for (Category category : categories) {
                if (article.getCategoryId().equals(category.getId())) {
                    article.setCategoryName(category.getName());
                }
            }
        }


        // 创建一个Map对象来存储文章列表和总数
        Map<String, Object> map = new HashMap<>();
        map.put("rows", articles);
        map.put("total", count);

        // 创建响应结果对象并设置数据、状态码和消息
        ResponseResult result = new ResponseResult();
        result.setData(map);
        result.setCode(AppHttpCodeEnum.SUCCESS.getCode());
        result.setMsg(AppHttpCodeEnum.SUCCESS.getMsg());

        // 返回响应结果
        return result;
    }


    // 根据文章ID获取文章详情和分类信息
    // 该方法处理HTTP GET请求，请求路径为"/article/{id}"，其中{id}是文章ID
    // 返回一个包含文章详情和分类信息的ResponseResult对象
    @RequestMapping("/{id}")
    public ResponseResult article(@PathVariable("id") Integer id) {
        // 通过文章ID获取文章对象
        Article article = articleDao.getById(id);
        // 通过文章对象中的分类ID获取分类对象
        Category category= categoryDao.getById(article.getCategoryId());
        // 将分类名称设置到文章对象中，以便于后续使用
        article.setCategoryName(category.getName());

        //-------------------------
        //从redis中获取viewCount
        Integer viewCount = (Integer) redisTemplate.opsForHash().get("article:viewCount", id.toString());
        article.setViewCount(viewCount.longValue());
        //-------------------------

        // 创建一个ResponseResult对象，用于封装返回结果
        ResponseResult<Article> result = new ResponseResult();
        // 将获取到的文章对象设置到结果中
        result.setData(article);
        // 设置HTTP状态码为200，表示请求成功
        result.setCode(AppHttpCodeEnum.SUCCESS.getCode());
        // 设置消息为"成功"，表示操作成功
        result.setMsg(AppHttpCodeEnum.SUCCESS.getMsg());
        // 返回封装好的结果对象
        return result;
    }

    @RequestMapping("/updateViewCount/{id}")
    public ResponseResult updateViewCount(@PathVariable("id") Integer id) {
        // 使用Redis的hash数据结构存储文章浏览量，以文章ID为字段，浏览量为值，并将指定文章的浏览量加1
        redisTemplate.boundHashOps("article:viewCount").increment(id.toString(), 1);
        return ResponseResult.okResult();
    }
}
