package com.filemanager.pro.service;

import org.springframework.stereotype.Component;

/**
 * PowerJob handler samples. Add real PowerJob annotations after introducing the worker starter.
 */
@Component
public class PowerJobHandlers {
    private final JobService jobService;

    public PowerJobHandlers(JobService jobService) {
        this.jobService = jobService;
    }

    public void cleanupTempFiles() {
        jobService.trigger("cleanup-temp");
    }

    public void cleanupExpiredLinks() {
        jobService.trigger("cleanup-links");
    }

    public void dailyStatistics() {
        jobService.trigger("daily-stat");
    }

    public void diskCapacityCheck() {
        jobService.trigger("disk-check");
    }
}
