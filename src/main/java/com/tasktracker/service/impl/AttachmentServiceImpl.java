package com.tasktracker.service.impl;

import com.tasktracker.dto.attachment.AttachmentResponse;
import com.tasktracker.entity.Attachment;
import com.tasktracker.entity.Task;
import com.tasktracker.entity.User;
import com.tasktracker.exception.ResourceNotFoundException;
import com.tasktracker.exception.UnauthorizedException;
import com.tasktracker.repository.AttachmentRepository;
import com.tasktracker.repository.TaskRepository;
import com.tasktracker.repository.UserRepository;
import com.tasktracker.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl implements AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final UserServiceImpl userService;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Override
    @Transactional
    public AttachmentResponse upload(Long taskId, MultipartFile file, Long userId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null
            ? file.getOriginalFilename() : "file");
        String storedFilename = UUID.randomUUID() + "_" + originalFilename;

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);
            Files.copy(file.getInputStream(), uploadPath.resolve(storedFilename), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage());
        }

        Attachment attachment = Attachment.builder()
            .filename(originalFilename)
            .fileUrl("/uploads/" + storedFilename)
            .fileType(file.getContentType())
            .fileSize(file.getSize())
            .task(task)
            .uploadedBy(user)
            .build();

        return toResponse(attachmentRepository.save(attachment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttachmentResponse> getByTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
        return attachmentRepository.findByTask(task).stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional
    public void delete(Long attachmentId, Long currentUserId) {
        Attachment attachment = attachmentRepository.findById(attachmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Attachment", attachmentId));
        if (!attachment.getUploadedBy().getId().equals(currentUserId)) {
            throw new UnauthorizedException("You can only delete your own attachments");
        }
        attachmentRepository.delete(attachment);
    }

    private AttachmentResponse toResponse(Attachment a) {
        return AttachmentResponse.builder()
            .id(a.getId())
            .filename(a.getFilename())
            .fileUrl(a.getFileUrl())
            .fileType(a.getFileType())
            .fileSize(a.getFileSize())
            .taskId(a.getTask().getId())
            .uploadedBy(userService.toResponse(a.getUploadedBy()))
            .createdAt(a.getCreatedAt())
            .build();
    }
}
