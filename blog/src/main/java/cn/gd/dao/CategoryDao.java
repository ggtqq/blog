package cn.gd.dao;

import cn.gd.po.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryDao {
    //${}:不能防止SQL注入漏洞   order by     #{}：能防止SQL注入漏洞  `order by`

    @Select("select id,name from category where id in (${ids})")
    List<Category> listCategoryName( String ids);

    @Select("select id,name from category ")
    List<Category> list();

    @Select("select id,name from category where id=#{categoryId}")
    Category getById(Long categoryId);
}