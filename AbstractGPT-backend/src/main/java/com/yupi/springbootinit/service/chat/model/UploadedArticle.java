package com.yupi.springbootinit.service.chat.model;

import com.yupi.springbootinit.model.entity.ArticleFile;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UploadedArticle {

    private ArticleFile articleFile;

    private String fileContent;

    private String title;
}
