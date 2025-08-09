package com.hongchu.mapper;

import com.hongchu.dto.LoginDTO;
import com.hongchu.dto.UserQueryDTO;
import com.hongchu.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    @Select("select * from edu_books.users where id = #{pubId}")
    User getByID(Long pubId);

    @Update("update edu_books.users set edu_books.users.password = #{newPassword} where edu_books.users.id = #{pubId}")
    void updatePassword(String newPassword, Long pubId);

    @Select("select * from edu_books.users where username = #{inputUsername}")
    User getByUsername(String inputUsername);

    @Select("select id, username, role, status, sex, name, id_number, school, email, create_time, update_time, picture from edu_books.users")
    List<User> getAll();

    @Insert("insert into users(username,password,role) values(#{username},#{password},3)")
    void reg(LoginDTO dto);

    List<User> listByCondition(UserQueryDTO userQueryDTO);

    @Delete("delete from edu_books.users where id = #{id}")
    void deleteById(Long id);

    @Insert("insert into edu_books.users(username, password, role, status, sex, name, id_number, school, email, picture) " +
            "values(#{username}, #{password}, #{role}, #{status}, #{sex}, #{name}, #{idNumber}, #{school}, #{email}, #{picture})")
    void insert(User user);

    void update(User user);
}
