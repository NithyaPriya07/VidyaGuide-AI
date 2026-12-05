package com.vidyaguide.service;

import com.vidyaguide.entity.ProgressRecord;
import com.vidyaguide.entity.User;
import com.vidyaguide.repository.ProgressRecordRepository;
import org.springframework.stereotype.Service;

@Service
public class ProgressLogService {

    private final ProgressRecordRepository progressRecordRepository;

    public ProgressLogService(ProgressRecordRepository progressRecordRepository) {
        this.progressRecordRepository = progressRecordRepository;
    }

    public void log(User user, String activityType, String title, String details, Integer metricValue) {
        ProgressRecord record = new ProgressRecord();
        record.setUser(user);
        record.setActivityType(activityType);
        record.setTitle(title);
        record.setDetails(details);
        record.setMetricValue(metricValue);
        progressRecordRepository.save(record);
    }
}
