package cn.gd.test;


import cn.gd.dao.ArticleDao;
import cn.gd.po.Article;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class TestRunner implements CommandLineRunner {

    @Autowired
    private ArticleDao articleDao;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 执行方法，将文章浏览量数据同步到Redis中
     * @param args 可变参数数组
     * @throws Exception 执行过程中可能抛出的异常
     */
    @Override
    public void run(String... args) throws Exception {
        // 从数据库查询所有文章信息
        List<Article> articles = articleDao.selconut();

        // 构建文章ID与浏览量的映射关系
        Map<String, Integer> map=new HashMap<>();
        for (Article article : articles) {
            map.put(article.getId().toString(),article.getViewCount().intValue());
        }

        // 将文章浏览量数据批量存储到Redis的hash结构中
        redisTemplate.opsForHash().putAll("article:viewCount",map);
    }

}