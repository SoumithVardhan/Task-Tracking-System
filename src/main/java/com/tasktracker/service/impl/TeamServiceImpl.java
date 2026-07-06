package com.tasktracker.service.impl;

import com.tasktracker.dto.team.CreateTeamRequest;
import com.tasktracker.dto.team.TeamResponse;
import com.tasktracker.dto.team.UpdateTeamRequest;
import com.tasktracker.entity.Team;
import com.tasktracker.entity.User;
import com.tasktracker.exception.ResourceNotFoundException;
import com.tasktracker.exception.UnauthorizedException;
import com.tasktracker.repository.TeamRepository;
import com.tasktracker.repository.UserRepository;
import com.tasktracker.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final UserServiceImpl userService;

    @Override
    @Transactional
    public TeamResponse create(CreateTeamRequest request, Long ownerId) {
        User owner = findUser(ownerId);
        Team team = Team.builder()
            .name(request.getName())
            .description(request.getDescription())
            .owner(owner)
            .build();
        team.getMembers().add(owner);
        return toResponse(teamRepository.save(team));
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponse getById(Long id) {
        return toResponse(findTeam(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamResponse> getMyTeams(Long userId) {
        User user = findUser(userId);
        // Combine teams owned by user and teams where user is a member
        return Stream.concat(
            teamRepository.findByOwner(user).stream(),
            teamRepository.findByMember(user).stream()
        ).distinct().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public TeamResponse update(Long id, UpdateTeamRequest request, Long currentUserId) {
        Team team = findTeam(id);
        assertOwner(team, currentUserId);

        if (StringUtils.hasText(request.getName())) team.setName(request.getName());
        if (request.getDescription() != null) team.setDescription(request.getDescription());

        return toResponse(teamRepository.save(team));
    }

    @Override
    @Transactional
    public void delete(Long id, Long currentUserId) {
        Team team = findTeam(id);
        assertOwner(team, currentUserId);
        teamRepository.delete(team);
    }

    @Override
    @Transactional
    public TeamResponse addMember(Long teamId, Long userId, Long currentUserId) {
        Team team = findTeam(teamId);
        assertOwner(team, currentUserId);
        User user = findUser(userId);
        team.getMembers().add(user);
        return toResponse(teamRepository.save(team));
    }

    @Override
    @Transactional
    public TeamResponse removeMember(Long teamId, Long userId, Long currentUserId) {
        Team team = findTeam(teamId);
        assertOwner(team, currentUserId);
        if (userId.equals(team.getOwner().getId())) {
            throw new UnauthorizedException("Cannot remove the team owner");
        }
        User user = findUser(userId);
        team.getMembers().remove(user);
        return toResponse(teamRepository.save(team));
    }

    private Team findTeam(Long id) {
        return teamRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Team", id));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private void assertOwner(Team team, Long userId) {
        if (!team.getOwner().getId().equals(userId)) {
            throw new UnauthorizedException("Only the team owner can perform this action");
        }
    }

    private TeamResponse toResponse(Team team) {
        return TeamResponse.builder()
            .id(team.getId())
            .name(team.getName())
            .description(team.getDescription())
            .owner(userService.toResponse(team.getOwner()))
            .members(team.getMembers().stream()
                .map(userService::toResponse)
                .collect(Collectors.toSet()))
            .taskCount(team.getTasks().size())
            .createdAt(team.getCreatedAt())
            .build();
    }
}
