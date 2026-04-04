package com.tasktracker.repository;

import com.tasktracker.entity.Task;
import com.tasktracker.entity.Team;
import com.tasktracker.entity.User;
import com.tasktracker.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByAssignee(User assignee);
    List<Task> findByTeam(Team team);
    List<Task> findByCreatedBy(User createdBy);
    List<Task> findByAssigneeAndStatus(User assignee, TaskStatus status);
    List<Task> findByTeamAndStatus(Team team, TaskStatus status);
}
