package com.fxy.mapper;

import com.fxy.pojo.Item;
import com.fxy.vo.OrderVO;
import com.fxy.vo.ProjectVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProjectMapper {
    List<ProjectVO> list(ProjectVO projectVO);
    List<ProjectVO> listWithItems(ProjectVO projectVO);
    //获取总数
    Integer queryProjectCount(ProjectVO projectVO);
    //查询
    List<Item> getAllItemList();
    //插入项目
    Integer addProject(@Param("projectVO") ProjectVO projectVO);

    Integer addItem(@Param("projectId")Integer projectId,@Param("items")Integer[] items);

    Integer updateProject(@Param("projectVO") ProjectVO projectVO);

    Integer deleteProjectItem(@Param("projectId")Integer projectId);

    ProjectVO getById(@Param("projectId") Integer projectId);

    Integer deleteProject(@Param("id") Integer id);

    Integer updateStatus(@Param("id") Integer id);

    Integer countByDeptId(Integer id);

    List<Item> itemsByProjectId(@Param("projectId") Integer projectId);

    Integer addItemsToProject(@Param("projectId") Integer projectId,
                              @Param("itemIds") Integer[] itemIds);

    Integer removeItemsFromProject(@Param("projectId") Integer projectId,
                                   @Param("itemIds") Integer[] itemIds);

}
