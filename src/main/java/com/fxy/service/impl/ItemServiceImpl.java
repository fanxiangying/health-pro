package com.fxy.service.impl;

import com.fxy.dto.ResponseDTO;
import com.fxy.mapper.ItemMapper;
import com.fxy.pojo.Item;
import com.fxy.service.ItemService;
import com.fxy.vo.ItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {
    @Autowired
    private ItemMapper itemMapper;
    public ResponseDTO query(ItemVO itemVO){
        //判断当前页是否为空
        if(itemVO.getCurrentPage()==null){
            itemVO.setCurrentPage(1);
        }
        if(itemVO.getPageSize()==null){
            itemVO.setPageSize(10);
        }
        int startPage=(itemVO.getCurrentPage()-1)*itemVO.getPageSize();
        itemVO.setStart(startPage);
        List<Item> list = itemMapper.query(itemVO);
        Integer total=itemMapper.queryCount(itemVO);
        //通过hashmap组装数据
        HashMap<String,Object> hashMap=new HashMap<String,Object>();
        hashMap.put("list",list);
        hashMap.put("total",total);
        return ResponseDTO.success(hashMap);
    }

    public ResponseDTO update(Item item) {
        if (item.getMaxVal() != null && item.getMaxVal().trim().isEmpty()) {
            item.setMaxVal(null);
        }
        if (item.getMinVal() != null && item.getMinVal().trim().isEmpty()) {
            item.setMinVal(null);
        }
        Integer res = itemMapper.update(item);
        return res > 0 ? ResponseDTO.success() : ResponseDTO.error();
    }



    @Transactional
    public ResponseDTO insert(Item item) {
        Integer res = itemMapper.insert(item);
        if (res > 0 && item.getDeptId() != null) {
            itemMapper.insertItemProjectRelation(item.getId(), item.getDeptId());
        }
        return res > 0 ? ResponseDTO.success() : ResponseDTO.error();
    }


    public ResponseDTO delete(Integer id){
        Integer usedCount = itemMapper.countItemUsed(id);
        if (usedCount > 0) {
            return new ResponseDTO(2, "该细项已被项目使用，不能删除", null);
        }
        itemMapper.delete(id); // 软删除
        return ResponseDTO.success();
    }

    public ResponseDTO updateStatus(Integer id){
        Integer res=itemMapper.updateStatus(id);
        if(res>0){
            return ResponseDTO.success();
        }
        return ResponseDTO.error();
    }
}
