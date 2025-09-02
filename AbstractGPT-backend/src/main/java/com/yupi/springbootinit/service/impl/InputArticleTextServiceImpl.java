package com.yupi.springbootinit.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yupi.springbootinit.model.entity.InputArticleText;
import com.yupi.springbootinit.service.InputArticleTextService;
import com.yupi.springbootinit.mapper.InputArticleTextMapper;
import org.springframework.stereotype.Service;

/**
* @author 86188
* @description 针对表【input_article_text(传入文本文章表)】的数据库操作Service实现
* @createDate 2025-04-14 10:33:34
*/
@Service
public class InputArticleTextServiceImpl extends ServiceImpl<InputArticleTextMapper, InputArticleText>
    implements InputArticleTextService{

}




