package com.example.mapper;

import com.example.handler.StringListTypeHandler;
import com.example.model.People;

import org.apache.ibatis.annotations.*;

/**
 * @author: BYDylan
 * @date: 2026-12-12 21:31:47
 * @description:
 */
@Mapper
public interface PeopleMapper {
    @Select("select * from people where id = #{id}")
    @Results({@Result(column = "roles", property = "roles", typeHandler = StringListTypeHandler.class)})
    People selectById(Long id);

    @Insert("insert into people(username,age) values (#{username},#{age})")
    int insert(People people);

    @Update("update people set username = #{username}, age = #{age} where id = #{id}")
    int update(People people);

    @Delete("delete from people where id = #{id}")
    int delete(Long id);
}
