package com.tasktracker.service;

import com.tasktracker.dto.comment.CommentResponse;
import com.tasktracker.dto.comment.CreateCommentRequest;

import java.util.List;

public interface CommentService {
    CommentResponse create(Long taskId, CreateCommentRequest request, Long authorId);
    List<CommentResponse> getByTask(Long taskId);
    CommentResponse update(Long commentId, CreateCommentRequest request, Long currentUserId);
    void delete(Long commentId, Long currentUserId);
}
