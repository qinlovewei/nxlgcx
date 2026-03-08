package com.nxlgcx.activity.service;

import com.nxlgcx.activity.dto.ProjectReviewReq;

import java.util.Map;

public interface TeacherProjectService {

    Map<String, Object> pendingProjects(long page, long pageSize);

    void reviewProject(Long projectId, ProjectReviewReq req);
}
