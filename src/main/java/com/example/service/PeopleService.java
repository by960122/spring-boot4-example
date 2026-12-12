package com.example.service;

import com.example.mapper.PeopleMapper;
import com.example.model.People;

import com.baomidou.dynamic.datasource.annotation.DS;
import org.springframework.stereotype.Service;

/**
 * @author: BYDylan
 * @date: 2026-12-12 21:32:49
 * @description:
 */
@Service
public class PeopleService {

    private final PeopleMapper mapper;

    public PeopleService(PeopleMapper mapper) {
        this.mapper = mapper;
    }

    @DS("master")
    public People master(Long id) {
        return mapper.selectById(id);
    }

    @DS("slave")
    public People slave(Long id) {
        return mapper.selectById(id);
    }

}
