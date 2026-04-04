package com.tasktracker.service;

import com.tasktracker.dto.team.CreateTeamRequest;
import com.tasktracker.dto.team.TeamResponse;
import com.tasktracker.dto.team.UpdateTeamRequest;

import java.util.List;

public interface TeamService {
    TeamResponse create(CreateTeamRequest request, Long ownerId);
    TeamResponse getById(Long id);
    List<TeamResponse> getMyTeams(Long userId);
    TeamResponse update(Long id, UpdateTeamRequest request, Long currentUserId);
    void delete(Long id, Long currentUserId);
    TeamResponse addMember(Long teamId, Long userId, Long currentUserId);
    TeamResponse removeMember(Long teamId, Long userId, Long currentUserId);
}
