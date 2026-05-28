package com.example.instadrop.controller;

import com.example.instadrop.model.FileEntity;
import com.example.instadrop.repository.FileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileRepository fileRepository;

    // 1. UPLOAD METHOD
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String fileName,
            @RequestParam(value = "password", required = false) String password) {
        try {
            String uniqueCode = UUID.randomUUID().toString().substring(0, 6);

            // File ko computer disk par save karna
            File uploadDir = new File("C:/fileshare_uploads/");
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            file.transferTo(new File("C:/fileshare_uploads/" + fileName));

            // Database entry
            FileEntity fileEntity = new FileEntity();
            fileEntity.setFileName(fileName);
            fileEntity.setFilePath("C:/fileshare_uploads/" + fileName);
            fileEntity.setFileCode(uniqueCode);
            fileEntity.setFileType(file.getContentType());
            fileEntity.setPassword(password);
            fileEntity.setUploadTime(LocalDateTime.now());
            fileEntity.setExpiryTime(LocalDateTime.now().plusHours(24));

            fileRepository.save(fileEntity);

            return ResponseEntity.ok("Successfully generated link: http://localhost:8082/api/files/download/" + uniqueCode);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }

    // 2. DOWNLOAD METHOD
    @GetMapping("/download/{fileCode}")
    public ResponseEntity<?> downloadFile(@PathVariable String fileCode) {
        try {
            // Database me file metadata dhoondhna
            FileEntity fileEntity = fileRepository.findAll().stream()
                    .filter(f -> f.getFileCode().equals(fileCode))
                    .findFirst()
                    .orElse(null);

            if (fileEntity == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: File record not found in database.");
            }

            // Actual file ko computer se uthana
            File file = new File(fileEntity.getFilePath());
            if (!file.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Error: File physically missing from C:/fileshare_uploads/ folder.");
            }

            byte[] fileContent = Files.readAllBytes(file.toPath());

            // Response headers set karna
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(fileEntity.getFileType() != null ? fileEntity.getFileType() : "application/octet-stream"));
            headers.setContentDispositionFormData("attachment", fileEntity.getFileName());

            return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}