package me.atomicstring.todo.dao;

import me.atomicstring.todo.data.Post;
import org.jdbi.v3.sqlobject.config.RegisterBeanMapper;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;

public interface PostDao {

	@SqlQuery("SELECT username, content from posts")
	@RegisterBeanMapper(Post.class)
	List<Post> getAllPosts();

	@SqlUpdate("INSERT into posts (username, content) VALUES (:username, :content)")
	@RegisterBeanMapper(Post.class)
	void insertPost(@BindBean Post post);

}
