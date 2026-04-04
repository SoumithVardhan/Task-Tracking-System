package com.tasktracker.service.impl;

import com.tasktracker.dto.comment.CommentResponse;
import com.tasktracker.dto.comment.CreateCommentRequest;
import com.tasktracker.entity.Comment;
import com.tasktracker.entity.Task;
import com.tasktracker.entity.User;
import com.tasktracker.exception.ResourceNotFoundException;
import com.tasktracker.exception.UnauthorizedException;
import com.tasktracker.repository.CommentRepository;
import com.tasktracker.repository.TaskRepository;
import com.tasktracker.repository.UserRepository;
import com.tasktracker.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final UserServiceImpl userService;

    @Override
    @Transactional
    public CommentResponse create(Long taskId, CreateCommentRequest request, Long authorId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
        User author = userRepository.findById(authorId)
            .orElseThrow(() -> new ResourceNotFoundException("User", authorId));

        Comment comment = Comment.builder()
            .content(request.getContent())
            .task(task)
            .author(author)
            .build();

        return toResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponse> getByTask(Long taskId) {
        Task task = taskRepository.findById(taskId)
            .orElseThrow(() -> new ResourceNotFoundException("Task", taskId));
        return commentRepository.findByTaskOrderByCreatedAtAsc(task).stream()
            .map(this::toResponse)
            .toList();
    }

    @Override
    @Transactional
    public CommentResponse update(Long commentId, CreateCommentRequest request, Long currentUserId) {
        Comment comment = findComment(commentId);
        if (!comment.getAuthor().getId().equals(currentUserId)) {
            throw new UnauthorizedException("You can only edit your own comments");
        }
        comment.setContent(request.getContent());
        return toResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public void delete(Long commentId, Long currentUserId) {
        Comment comment = findComment(commentId);
        if (!comment.getAuthor().getId().equals(currentUserId)) {
            throw new UnauthorizedException("You can only delete your own comments");
        }
        commentRepository.delete(comment);
    }

    private Comment findComment(Long id) {
        return commentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Comment", id));
    }

    private CommentResponse toResponse(Comment comment) {
        return CommentResponse.builder()
            .id(comment.getId())
            .content(comment.getContent())
            .taskId(comment.getTask().getId())
            .author(userService.toResponse(comment.getAuthor()))
            .createdAt(comment.getCreatedAt())
            .updatedAt(comment.getUpdatedAt())
            .build();
    }
}
