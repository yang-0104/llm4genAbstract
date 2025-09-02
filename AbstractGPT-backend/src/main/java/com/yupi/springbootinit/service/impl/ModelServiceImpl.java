package com.yupi.springbootinit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.model.entity.Model;
import com.yupi.springbootinit.service.ModelService;
import com.yupi.springbootinit.mapper.ModelMapper;
import org.springframework.stereotype.Service;

/**
* @author 86188
* @description 针对表【model(大模型表)】的数据库操作Service实现
* @createDate 2025-05-11 10:22:16
*/
@Service
public class ModelServiceImpl extends ServiceImpl<ModelMapper, Model>
    implements ModelService{

}




