package cn.gd.test;


import cn.gd.dao.ArticleDao;
import cn.gd.po.Article;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class TestJob {
    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private ArticleDao articleDao;

    /**
     * 定时任务方法，每天凌晨2点执行文章浏览量统计更新
     * 从Redis中获取文章浏览量数据，同步到数据库中
     */
    @Scheduled(cron = "1 * * * * ?")
    public void run() {
        // 从Redis中获取所有文章的浏览量统计
        Map<String, Integer> viewCount = redisTemplate.opsForHash().entries("article:viewCount");

        // 遍历所有文章的浏览量数据，更新到数据库
        for (String s : viewCount.keySet()) {
            Integer integer = viewCount.get(s);
            Article article = new Article();
            article.setId(Long.valueOf(s));
            article.setViewCount(integer.longValue());
            articleDao.updateViewCount(article);
        }
    }
}