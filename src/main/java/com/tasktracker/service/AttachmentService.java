package com.tasktracker.service;

import com.tasktracker.dto.attachment.AttachmentResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AttachmentService {
    AttachmentResponse upload(Long taskId, MultipartFile file, Long userId);
    List<AttachmentResponse> getByTask(Long taskId);
    void delete(Long attachmentId, Long currentUserId);
}
