package com.nxlgcx.activity.service;

import com.nxlgcx.activity.dto.ProjectCreateReq;
import com.nxlgcx.activity.vo.TeacherOptionVO;

import java.util.List;
import java.util.Map;

public interface StudentProjectService {

    Long createProject(ProjectCreateReq req);

    Map<String, Object> myProjects(long page, long pageSize);

    List<TeacherOptionVO> teacherOptions(String keyword);

    void updateProject(Long projectId, ProjectCreateReq req);
}
