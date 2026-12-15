    package com.fxy.service;

    import com.fxy.dto.ResponseDTO;
    import com.fxy.pojo.Item;
    import com.fxy.vo.ItemVO;

    public interface ItemService {
        ResponseDTO query(ItemVO itemVO);

        ResponseDTO update(Item item);

        ResponseDTO insert(Item item);

        ResponseDTO delete(Integer id);

        ResponseDTO updateStatus(Integer id);
    }
