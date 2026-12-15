package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.ProjectMapper;
import com.fxy.pojo.Item;
import com.fxy.service.ProjectService;
import com.fxy.vo.ProjectVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {
    @Autowired
    private ProjectMapper projectMapper;

    @Override
    public ResponseDTO list(ProjectVO projectVO) {
        // 1. 保护性逻辑：确保页码至少为 1
        int current = (projectVO.getCurrentPage() == null || projectVO.getCurrentPage() < 1)
                ? 1 : projectVO.getCurrentPage();
        int size = (projectVO.getPageSize() == null) ? 10 : projectVO.getPageSize();
        // 2. 计算起始行，赋值给专门的 start 字段
        int offset = (current - 1) * size;
        projectVO.setStart(offset);
        // 3. 这里的 pageSize 保持原样
        projectVO.setPageSize(size);
        List<ProjectVO> list = projectMapper.list(projectVO);
        Integer total = projectMapper.queryProjectCount(projectVO);

        HashMap<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", total);
        return ResponseDTO.success(map);
    }
    @Override
    public ResponseDTO listWithItems(ProjectVO projectVO) {
        int current = (projectVO.getCurrentPage() == null || projectVO.getCurrentPage() < 1)
                ? 1 : projectVO.getCurrentPage();
        int size = (projectVO.getPageSize() == null) ? 10 : projectVO.getPageSize();
        int offset = (current - 1) * size;
        projectVO.setStart(offset);
        projectVO.setPageSize(size);

        // ❗️关键修复点：调用 listWithItems 而不是 list
        List<ProjectVO> list = projectMapper.listWithItems(projectVO);
        Integer total = projectMapper.queryProjectCount(projectVO);

        HashMap<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", total);
        return ResponseDTO.success(map);
    }

    public ResponseDTO getAllItemList(){
        List<Item> list = projectMapper.getAllItemList();
        if(!list.isEmpty()){
            return ResponseDTO.success(list);
        }
        return ResponseDTO.error();
    }

    @Override
    public ResponseDTO addProject(ProjectVO projectVO) {
        //插入项目并获取自增主键
        Integer res=projectMapper.addProject(projectVO);
        //插入细项
        Integer resItem=projectMapper.addItem(projectVO.getProjectId(),projectVO.getChangeItem());
        if(resItem>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO deleteProject(Integer id) {
        Integer res=projectMapper.deleteProject(id);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO updateProject(ProjectVO projectVO) {
        // 1) 更新项目基本信息
        Integer res = projectMapper.updateProject(projectVO);
        if (res <= 0) {
            return ResponseDTO.error();
        }

        // 2) 增量移除
        if (projectVO.getRemoveItemIds() != null && projectVO.getRemoveItemIds().length > 0) {
            projectMapper.removeItemsFromProject(projectVO.getProjectId(), projectVO.getRemoveItemIds());
        }

        // 3) 增量新增
        if (projectVO.getAddItemIds() != null && projectVO.getAddItemIds().length > 0) {
            projectMapper.addItemsToProject(projectVO.getProjectId(), projectVO.getAddItemIds());
        }

        return ResponseDTO.success();
    }


    public ResponseDTO getById(Integer projectId) {
        ProjectVO projectVO = projectMapper.getById(projectId);
        return ResponseDTO.success(projectVO);
    }

    public ResponseDTO updateStatus(Integer id){
        Integer res=projectMapper.updateStatus(id);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }

    public ResponseDTO itemsByProjectId(Integer projectId){
        List<Item> list = projectMapper.itemsByProjectId(projectId);
        return ResponseDTO.success(list);
    }
}
