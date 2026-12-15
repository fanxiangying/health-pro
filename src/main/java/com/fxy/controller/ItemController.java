package com.fxy.controller;

import com.fxy.dto.ResponseDTO;
import com.fxy.pojo.Item;
import com.fxy.service.ItemService;
import com.fxy.vo.ItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/item")
public class ItemController {
    @Autowired
    private ItemService itemService;
    @RequestMapping("/query")
    public ResponseDTO query(ItemVO itemVO){
        System.out.println("itemVO="+itemVO);
        return itemService.query(itemVO);
    }

    @RequestMapping("/update")
    public ResponseDTO update(Item item){
        System.out.println("item="+item);
        return itemService.update(item);
    }

    @RequestMapping("/insert")
    public ResponseDTO insert(Item item){
        System.out.println("item="+item);
        return itemService.insert(item);
    }

    @RequestMapping("/delete")
    public ResponseDTO delete(Integer id){
        System.out.println("id="+id);
        return itemService.delete(id);
    }

    @RequestMapping("/updateStatus")
    public ResponseDTO updateStatus(Integer id){
        return itemService.updateStatus(id);
    }
}
