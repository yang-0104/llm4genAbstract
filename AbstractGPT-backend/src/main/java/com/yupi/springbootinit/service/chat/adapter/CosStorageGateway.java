package com.yupi.springbootinit.service.chat.adapter;

import com.yupi.springbootinit.manager.CosManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Component
@Slf4j
public class CosStorageGateway {

    @Resource
    private CosManager cosManager;

    public String upload(MultipartFile multipartFile) throws IOException {
        String originalFilename = multipartFile.getOriginalFilename();
        String safeOriginalFilename = originalFilename == null ? "upload.bin" : originalFilename;
        String fileExtension = safeOriginalFilename.contains(".")
                ? safeOriginalFilename.substring(safeOriginalFilename.lastIndexOf("."))
                : "";
        String filename = UUID.randomUUID().toString().replace("-", "") + fileExtension;
        File tempFile = File.createTempFile("abstract-gpt-", filename);
        try {
            multipartFile.transferTo(tempFile);
            cosManager.putObject(filename, tempFile);
            return "/" + filename;
        } finally {
            if (tempFile.exists() && !tempFile.delete()) {
                log.warn("Failed to delete temp upload file {}", tempFile.getAbsolutePath());
            }
        }
    }
}
