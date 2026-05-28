package com.example.instadrop.repository;

import com.example.instadrop.model.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FileRepository extends JpaRepository<FileEntity, Long> {
    Optional<FileEntity> findByFileCode(String fileCode);
}
