package com.example.instadrop.service;

import com.example.instadrop.model.FileEntity;
import com.example.instadrop.repository.FileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class FileService {

    @Autowired
    private FileRepository fileRepository;

    private final String UPLOAD_DIR = "C:/fileshare_uploads/";

    public String uploadFile(MultipartFile file, String password) throws Exception {
        File directory = new File(UPLOAD_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String originalFileName = file.getOriginalFilename();
        Path filePath = Paths.get(UPLOAD_DIR + System.currentTimeMillis() + "_" + originalFileName);
        Files.copy(file.getInputStream(), filePath);

        String uniqueCode = UUID.randomUUID().toString().substring(0, 6);

        FileEntity fileEntity = new FileEntity();
        fileEntity.setFileName(originalFileName);
        fileEntity.setFileType(file.getContentType());
        fileEntity.setFilePath(filePath.toString());
        fileEntity.setFileCode(uniqueCode);
        fileEntity.setPassword(password);
        fileEntity.setUploadTime(LocalDateTime.now());
        fileEntity.setExpiryTime(LocalDateTime.now().plusHours(24));

        fileRepository.save(fileEntity);

        return "http://localhost:8082/api/files/download/" + uniqueCode;
    }

    public FileEntity getFileByCode(String fileCode) {
        return fileRepository.findByFileCode(fileCode)
                .orElseThrow(() -> new RuntimeException("File not found"));
    }
}
