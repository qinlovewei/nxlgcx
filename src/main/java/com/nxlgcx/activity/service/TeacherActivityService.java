package com.nxlgcx.activity.service;

import com.nxlgcx.activity.dto.RegistrationReviewReq;

import java.util.Map;

public interface TeacherActivityService {

    Map<String, Object> pendingRegistrations(long page, long pageSize);

    void reviewRegistration(Long registrationId, RegistrationReviewReq req);
}
