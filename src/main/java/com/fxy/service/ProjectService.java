package com.fxy.service;

import com.fxy.dto.ResponseDTO;
import com.fxy.vo.DoctorVO;
import com.fxy.vo.OrderVO;
import com.fxy.vo.ProjectVO;


public interface ProjectService {
    ResponseDTO list(ProjectVO projectVO);

    ResponseDTO listWithItems(ProjectVO projectVO);

    ResponseDTO getAllItemList();

    ResponseDTO addProject(ProjectVO projectVO);

    ResponseDTO deleteProject(Integer id);

    ResponseDTO updateProject(ProjectVO projectVO);

    ResponseDTO updateStatus(Integer id);

    ResponseDTO getById(Integer projectId);

    ResponseDTO itemsByProjectId(Integer projectId);
}
