package com.example.mapper;

import java.util.List;

import com.example.model.SysJob;

import com.baomidou.dynamic.datasource.annotation.DS;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * @author: BYDylan
 * @date: 2026-12-13 00:36:31
 * @description:
 */
@DS("master")
@Mapper
public interface JobMapper {
    @Select("""
            select
            id,
            job_name,
            cron,
            enable
            from sys_job
        """)
    List<SysJob> findAllCrons();

}