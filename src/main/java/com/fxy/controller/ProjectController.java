package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.pojo.Item;
import com.fxy.service.ProjectService;
import com.fxy.vo.OrderVO;
import com.fxy.vo.ProjectVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/project")
public class ProjectController {
    @Autowired
    private ProjectService projectService;

    @RequestMapping("/list")
    public ResponseDTO list(ProjectVO projectVO) {
        return projectService.list(projectVO);
    }

    @RequestMapping("/listWithItems")
    public ResponseDTO listWithItems(ProjectVO projectVO) {
        return projectService.listWithItems(projectVO);
    }

    @RequestMapping("/getAllItemList")
    public ResponseDTO getAllItemList(){
        return projectService.getAllItemList();
    }
    @RequestMapping("/addProject")
    public ResponseDTO addProject(ProjectVO projectVO) {
        System.out.println(projectVO);
        return projectService.addProject(projectVO);
    }

    @RequestMapping("/deleteProject")
    public ResponseDTO deleteProject(Integer id){
        System.out.println("id="+id);
        return projectService.deleteProject(id);
    }

    //修改项目
    @RequestMapping("/updateProject")
    public ResponseDTO updateProject(ProjectVO projectVO) {
        return projectService.updateProject(projectVO);
    }

    //修改状态
    @RequestMapping("/updateStatus")
    public ResponseDTO updateStatus(Integer id){
        return projectService.updateStatus(id);
    }

    @RequestMapping("/getById")
    public ResponseDTO getById(@RequestParam Integer projectId) {
        return projectService.getById(projectId);
    }

    @RequestMapping("/itemsByProjectId")
    public ResponseDTO itemsByProjectId(@RequestParam Integer projectId) {
        return projectService.itemsByProjectId(projectId);
    }
}
