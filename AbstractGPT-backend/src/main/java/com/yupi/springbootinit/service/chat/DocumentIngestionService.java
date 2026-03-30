package com.yupi.springbootinit.service.chat;

import cn.hutool.core.io.resource.InputStreamResource;
import com.yupi.springbootinit.model.entity.ArticleFile;
import com.yupi.springbootinit.service.ArticleFileService;
import com.yupi.springbootinit.service.chat.adapter.CosStorageGateway;
import com.yupi.springbootinit.service.chat.adapter.MoonshotDocumentGateway;
import com.yupi.springbootinit.service.chat.model.UploadedArticle;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;

@Service
public class DocumentIngestionService {

    @Resource
    private ArticleFileService articleFileService;

    @Resource
    private CosStorageGateway cosStorageGateway;

    @Resource
    private MoonshotDocumentGateway moonshotDocumentGateway;

    public UploadedArticle ingestUploadedFile(MultipartFile multipartFile, Long userId) throws IOException {
        InputStreamResource inputStreamResource = new InputStreamResource(
                multipartFile.getInputStream(),
                multipartFile.getOriginalFilename()
        );
        String fileUrl = cosStorageGateway.upload(multipartFile);
        String kimiId = moonshotDocumentGateway.uploadForExtraction(inputStreamResource);
        String fileContent = moonshotDocumentGateway.getFileContent(kimiId);

        ArticleFile articleFile = new ArticleFile();
        articleFile.setKimiId(kimiId);
        articleFile.setType(multipartFile.getContentType());
        articleFile.setName(multipartFile.getOriginalFilename());
        articleFile.setSize(String.valueOf((double) multipartFile.getSize() / 1024 / 1024));
        articleFile.setFileUrl(fileUrl);
        articleFile.setUserId(userId);
        articleFileService.save(articleFile);

        String title = StringUtils.defaultIfBlank(multipartFile.getOriginalFilename(), "未命名文档");
        return new UploadedArticle(articleFile, fileContent, title);
    }

    public String loadFileContent(ArticleFile articleFile) {
        return moonshotDocumentGateway.getFileContent(articleFile.getKimiId());
    }
}
