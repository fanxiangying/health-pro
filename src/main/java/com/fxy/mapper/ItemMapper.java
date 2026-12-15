package com.fxy.mapper;

import com.fxy.pojo.Item;
import com.fxy.vo.ItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ItemMapper {
    //1.返回值 2.参数
    List<Item> query(@Param("itemVO")ItemVO itemVO);

    Integer queryCount(@Param("itemVO")ItemVO itemVO);

    Integer update(@Param("item")Item item);

    Integer insert(@Param("item")Item item);
    Item queryItemByName(@Param("name")String name);

    Integer delete(@Param("id")Integer id);

    Integer updateStatus(Integer id);

    Integer countItemUsed(@Param("itemId") Integer itemId);

    Integer insertItemProjectRelation(@Param("itemId") Integer itemId, @Param("deptId") Integer deptId);

}
