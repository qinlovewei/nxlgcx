package com.nxlgcx.activity.service;

import com.nxlgcx.activity.dto.ActivityCreateReq;

import java.util.Map;

public interface AdminActivityService {

    Long createActivity(ActivityCreateReq req);

    void publishActivity(Long activityId);

    Map<String, Object> overview();
}
