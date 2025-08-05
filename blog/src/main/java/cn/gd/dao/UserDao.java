package cn.gd.dao;

import cn.gd.po.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserDao {

    @Update("update sys_user set nick_name=#{nickName},sex=#{sex},avatar=#{avatar},update_time=#{updateTime} where id=#{id}")
    void updata(User user);

    @Select("select * from sys_user where user_name=#{userName}")
    User login(String userName);

    @Select("select nick_name from sys_user where id=#{toCommentUserId}")
    String byId(Long toCommentUserId);

    @Insert("insert into sys_user(user_name,nick_name,password,email,create_time,update_time) values(#{userName},#{nickName},#{password},#{email},#{createTime},#{updateTime})")
    void register(User user);
}