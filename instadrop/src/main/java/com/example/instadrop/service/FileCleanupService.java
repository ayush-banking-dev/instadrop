package com.example.instadrop.service;

import com.example.instadrop.model.FileEntity;
import com.example.instadrop.repository.FileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FileCleanupService {

    @Autowired
    private FileRepository fileRepository;

    @Scheduled(fixedRate = 10000)
    public void cleanExpiredFiles() {
        LocalDateTime now = LocalDateTime.now();
        List<FileEntity> allFiles = fileRepository.findAll();

        for (FileEntity fileEntity : allFiles) {
            if (now.isAfter(fileEntity.getExpiryTime())) {
                try {
                    File fileOnDisk = new File(fileEntity.getFilePath());
                    if (fileOnDisk.exists()) {
                        fileOnDisk.delete();
                    }
                    fileRepository.delete(fileEntity);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }
}
