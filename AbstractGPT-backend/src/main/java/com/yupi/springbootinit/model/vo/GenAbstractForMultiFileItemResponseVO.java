package com.yupi.springbootinit.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class GenAbstractForMultiFileItemResponseVO {
    List<GenAbstractForMultiFileItemVO> items;
    String session_id;
}
