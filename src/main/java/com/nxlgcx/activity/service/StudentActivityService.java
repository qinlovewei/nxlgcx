package com.nxlgcx.activity.service;

import com.nxlgcx.activity.dto.ActivityRegisterReq;

import java.util.Map;

public interface StudentActivityService {

    Map<String, Object> listActivities(long page, long pageSize, String keyword);

    void register(Long activityId, ActivityRegisterReq req);

    Map<String, Object> myRegistrations(long page, long pageSize);
}
