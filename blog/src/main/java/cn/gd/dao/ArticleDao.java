package cn.gd.dao;

import cn.gd.po.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ArticleDao {

    @Select("select id,title,view_count from article order by view_count desc LIMIT 0,10")
    List<Article> listArticle();

    @Select("select category_id from article group by category_id")
    List<Integer> getCategoryIds();

    @Select("select * from article where status=0 order by is_top desc LIMIT #{i},#{pageSize}")
    List<Article> articleList(@Param("i") int i, @Param("pageSize") Integer pageSize);

    @Select("select * from article where status=0 and category_id=#{categoryId} order by is_top desc LIMIT #{i},#{pageSize}")
    List<Article> articleListCategoryId(@Param("i") int i, @Param("pageSize") Integer pageSize, @Param("categoryId") Integer categoryId);

    @Select("select count(*) from article where status=0  ")
    int getCount();

    @Select("select count(*) from article where status=0 and category_id=#{categoryId} ")
    int getCountCategoryId(@Param("categoryId") Integer categoryId);

    @Select("select * from article where id=#{id}")
    Article getById(Integer id);

    @Select("select id,view_count from article ")
    List<Article> selconut();

    @Update("update article set view_count=#{viewCount} where id=#{id}")
    void updateViewCount(Article article);
}