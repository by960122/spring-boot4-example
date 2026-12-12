package com.example.cron;

import java.time.LocalDateTime;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author: BYDylan
 * @date: 2026-12-13 00:34:39
 * @description:
 */
@Slf4j
@Component("clearLog")
public class ClearLogJob implements JobHandler {

    @Override
    public void execute() {
        log.info("clear cron: {}", LocalDateTime.now());
    }
}