package com.tasktracker.controller;

import com.tasktracker.dto.attachment.AttachmentResponse;
import com.tasktracker.security.UserPrincipal;
import com.tasktracker.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/attachments")
@RequiredArgsConstructor
@Tag(name = "Attachments", description = "Task file attachments")
@SecurityRequirement(name = "Bearer Authentication")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a file attachment to a task")
    public ResponseEntity<AttachmentResponse> uploadAttachment(
            @PathVariable Long taskId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(attachmentService.upload(taskId, file, currentUser.getId()));
    }

    @GetMapping
    @Operation(summary = "Get all attachments for a task")
    public ResponseEntity<List<AttachmentResponse>> getAttachments(@PathVariable Long taskId) {
        return ResponseEntity.ok(attachmentService.getByTask(taskId));
    }

    @DeleteMapping("/{attachmentId}")
    @Operation(summary = "Delete an attachment")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable Long taskId,
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        attachmentService.delete(attachmentId, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
