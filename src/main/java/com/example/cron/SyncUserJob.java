package com.example.cron;

import java.time.LocalDateTime;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author: BYDylan
 * @date: 2026-12-13 00:33:58
 * @description:
 */
@Slf4j
@Component("syncUser")
public class SyncUserJob implements JobHandler {

    @Override
    public void execute() {
        log.info("sync cron: {}", LocalDateTime.now());
    }
}