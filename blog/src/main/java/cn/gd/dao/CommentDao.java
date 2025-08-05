package cn.gd.dao;

import cn.gd.po.Comment;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentDao {

    @Select("select * from comment where article_id=#{articleId} and root_id=-1 order by create_time desc limit #{i},#{pageSize}")
    List<Comment> list(@Param("articleId") Long articleId,@Param("i") int i,@Param("pageSize") Integer pageSize);

    @Select("select count(*) from comment where article_id=#{articleId} and root_id=-1")
    Integer count(Long articleId);

    @Select("select * from comment where article_id= #{articleId} and root_id != -1")
    List<Comment> listNOtRoot(Long articleId);

    @Insert("insert into comment(article_id,root_id,content,to_comment_user_id,to_comment_id,create_by,create_time,update_by,update_time,del_flag) values(#{articleId},#{rootId},#{content},#{toCommentUserId},#{toCommentId},#{createBy},#{createTime},#{updateBy},#{updateTime},#{delFlag})")
    void insert(Comment comment);
}