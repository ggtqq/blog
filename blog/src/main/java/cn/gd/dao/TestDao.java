package cn.gd.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TestDao {

    @Select("select count(*) from article")
    int getCount();

    @Select("select title from article where id=#{id}")
    String getNameId(int id);

}
