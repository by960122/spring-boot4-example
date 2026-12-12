package com.example.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

/**
 * @author: BYDylan
 * @date: 2026-12-13 00:36:09
 * @description:
 */
@Data
public class SysJob {
    private Long id;

    private String jobName;

    private String cron;

    private Integer enable;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSS")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss.SSS")
    private LocalDateTime updateTime;
}