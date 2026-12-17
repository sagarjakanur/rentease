package com.rentease.organization;

import com.rentease.auth.User;
import com.rentease.auth.UserRepository;
import com.rentease.common.audit.AuditLog;
import com.rentease.common.audit.AuditLogRepository;
import com.rentease.common.audit.AuditService;
import com.rentease.common.exception.ConflictException;
import com.rentease.common.exception.ResourceNotFoundException;
import com.rentease.organization.dto.AdminOrganizationResponse;
import com.rentease.organization.dto.AuditLogResponse;
import com.rentease.organization.dto.CreateStaffRequest;
import com.rentease.organization.dto.OrganizationSettingsResponse;
import com.rentease.organization.dto.StaffMemberResponse;
import com.rentease.organization.dto.UpdateOrganizationSettingsRequest;
import com.rentease.security.TenantContext;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Manages organization settings, UPI details, staff manager accounts, and platform admin actions.
 */
@Service
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final AuditLogRepository auditLogRepository;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository memberRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuditService auditService,
            AuditLogRepository auditLogRepository
    ) {
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public OrganizationSettingsResponse getCurrentSettings() {
        UUID orgId = TenantContext.requireOrganizationId();
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        return toSettingsResponse(org);
    }

    @Transactional
    public OrganizationSettingsResponse updateCurrentSettings(UpdateOrganizationSettingsRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        org.setName(request.name().trim());
        org.setPhone(trimOrNull(request.phone()));
        org.setEmail(trimOrNull(request.email()));
        org.setUpiId(trimOrNull(request.upiId()));
        org.setUpiPayeeName(trimOrNull(request.upiPayeeName()));

        Organization saved = organizationRepository.save(org);
        auditService.record("ORGANIZATION_SETTINGS_UPDATED", "ORGANIZATION", saved.getId(),
                "Updated organization details and UPI settings");
        return toSettingsResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StaffMemberResponse> listStaff() {
        UUID orgId = TenantContext.requireOrganizationId();
        List<OrganizationMember> members = memberRepository.findByOrganizationIdAndRoleInOrderByCreatedAtAsc(
                orgId,
                List.of(OrganizationRole.OWNER, OrganizationRole.MANAGER)
        );
        List<UUID> userIds = members.stream().map(OrganizationMember::getUserId).toList();
        Map<UUID, User> usersById = userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        return members.stream()
                .filter(member -> usersById.containsKey(member.getUserId()))
                .map(member -> toStaffResponse(member, usersById.get(member.getUserId())))
                .toList();
    }

    @Transactional
    public StaffMemberResponse createManager(CreateStaffRequest request) {
        UUID orgId = TenantContext.requireOrganizationId();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        String phone = request.phone().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new ConflictException("An account with this mobile number already exists");
        }

        User user = userRepository.save(new User(
                request.fullName().trim(),
                email,
                phone,
                passwordEncoder.encode(request.password())
        ));

        OrganizationMember member = memberRepository.save(
                new OrganizationMember(orgId, user.getId(), OrganizationRole.MANAGER)
        );

        auditService.record("STAFF_CREATED", "ORGANIZATION_MEMBER", member.getId(),
                "Added manager account for " + user.getEmail());
        return toStaffResponse(member, user);
    }

    @Transactional
    public StaffMemberResponse toggleStaffActive(UUID memberId) {
        UUID orgId = TenantContext.requireOrganizationId();
        OrganizationMember member = memberRepository.findByIdAndOrganizationId(memberId, orgId)
                .orElseThrow(() -> new ResourceNotFoundException("Staff member not found"));

        if (member.getRole() == OrganizationRole.OWNER) {
            throw new IllegalArgumentException("Primary owner membership cannot be deactivated");
        }

        member.setActive(!member.isActive());
        OrganizationMember saved = memberRepository.save(member);
        User user = userRepository.findById(saved.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(saved.isActive());
        userRepository.save(user);

        auditService.record("STAFF_STATUS_CHANGED", "ORGANIZATION_MEMBER", saved.getId(),
                "Changed manager active state to " + saved.isActive());
        return toStaffResponse(saved, user);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> listAuditLogs() {
        UUID orgId = TenantContext.requireOrganizationId();
        List<AuditLog> logs = auditLogRepository.findTop50ByOrganizationIdOrderByCreatedAtDesc(orgId);
        List<UUID> actorIds = logs.stream().map(AuditLog::getActorUserId).distinct().toList();
        Map<UUID, String> actorNames = userRepository.findAllById(actorIds).stream()
                .collect(Collectors.toMap(User::getId, User::getFullName));

        return logs.stream()
                .map(log -> new AuditLogResponse(
                        log.getId(),
                        actorNames.getOrDefault(log.getActorUserId(), "System"),
                        log.getAction(),
                        log.getEntityType(),
                        log.getEntityId(),
                        log.getSummary(),
                        log.getCreatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdminOrganizationResponse> listAllOrganizationsForAdmin() {
        return organizationRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(org -> new AdminOrganizationResponse(
                        org.getId(),
                        org.getName(),
                        org.getSlug(),
                        org.getPhone(),
                        org.getEmail(),
                        org.getStatus(),
                        org.getCreatedAt()
                ))
                .toList();
    }

    @Transactional
    public AdminOrganizationResponse updateOrganizationStatus(UUID organizationId, OrganizationStatus status) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        org.setStatus(status);
        Organization saved = organizationRepository.save(org);

        auditService.recordForOrganization(
                saved.getId(),
                TenantContext.requireUserId(),
                "ORGANIZATION_STATUS_UPDATED",
                "ORGANIZATION",
                saved.getId(),
                "Platform admin updated status to " + status
        );

        return new AdminOrganizationResponse(
                saved.getId(),
                saved.getName(),
                saved.getSlug(),
                saved.getPhone(),
                saved.getEmail(),
                saved.getStatus(),
                saved.getCreatedAt()
        );
    }

    private OrganizationSettingsResponse toSettingsResponse(Organization org) {
        return new OrganizationSettingsResponse(
                org.getId(),
                org.getName(),
                org.getSlug(),
                org.getPhone(),
                org.getEmail(),
                org.getUpiId(),
                org.getUpiPayeeName(),
                org.getStatus()
        );
    }

    private StaffMemberResponse toStaffResponse(OrganizationMember member, User user) {
        return new StaffMemberResponse(
                member.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                member.getRole(),
                member.isActive()
        );
    }

    private String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
