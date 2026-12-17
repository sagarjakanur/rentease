package com.rentease.auth;

import com.rentease.auth.dto.AuthResponse;
import com.rentease.auth.dto.LoginRequest;
import com.rentease.auth.dto.RegisterBusinessRequest;
import com.rentease.auth.dto.UserSummaryResponse;
import com.rentease.common.exception.ConflictException;
import com.rentease.common.exception.UnauthorizedException;
import com.rentease.organization.Organization;
import com.rentease.organization.OrganizationMember;
import com.rentease.organization.OrganizationMemberRepository;
import com.rentease.organization.OrganizationRepository;
import com.rentease.organization.OrganizationRole;
import com.rentease.organization.OrganizationStatus;
import com.rentease.security.AuthenticatedUser;
import com.rentease.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

/**
 * Handles business registration, password verification, JWT issuance, and current-user lookup.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository memberRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registerBusiness(RegisterBusinessRequest request) {
        String email = normalizeEmail(request.email());
        String phone = request.phone().trim();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new ConflictException("An account with this mobile number already exists");
        }

        String slug = generateUniqueSlug(request.businessName());
        Organization organization = organizationRepository.save(
                new Organization(request.businessName().trim(), slug, phone, email)
        );

        String passwordHash = passwordEncoder.encode(request.password());
        User user = userRepository.save(
                new User(request.fullName().trim(), email, phone, passwordHash)
        );

        memberRepository.save(
                new OrganizationMember(organization.getId(), user.getId(), OrganizationRole.OWNER)
        );

        return buildAuthResponse(user, organization.getId(), organization.getName(), OrganizationRole.OWNER.name());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        if (user.isPlatformAdmin()) {
            return buildAuthResponse(user, null, null, "SUPER_ADMIN");
        }

        OrganizationMember membership = memberRepository
                .findFirstByUserIdAndActiveTrueOrderByCreatedAtAsc(user.getId())
                .orElseThrow(() -> new UnauthorizedException("No active organization membership found"));

        Organization organization = organizationRepository.findById(membership.getOrganizationId())
                .orElseThrow(() -> new UnauthorizedException("Organization not found"));

        if (organization.getStatus() != OrganizationStatus.ACTIVE) {
            throw new UnauthorizedException("Organization account is suspended");
        }

        return buildAuthResponse(user, organization.getId(), organization.getName(), membership.getRole().name());
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse getCurrentUser(AuthenticatedUser principal) {
        User user = userRepository.findById(principal.userId())
                .orElseThrow(() -> new UnauthorizedException("User account not found"));

        if (!user.isActive()) {
            throw new UnauthorizedException("User account is inactive");
        }

        String organizationName = null;
        if (principal.organizationId() != null) {
            organizationName = organizationRepository.findById(principal.organizationId())
                    .map(Organization::getName)
                    .orElse(null);
        }

        return new UserSummaryResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                principal.role(),
                principal.organizationId(),
                organizationName
        );
    }

    private AuthResponse buildAuthResponse(
            User user,
            UUID organizationId,
            String organizationName,
            String role
    ) {
        AuthenticatedUser principal = new AuthenticatedUser(
                user.getId(),
                organizationId,
                user.getEmail(),
                role,
                user.isPlatformAdmin()
        );
        String token = jwtService.generateToken(principal);
        UserSummaryResponse summary = new UserSummaryResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                role,
                organizationId,
                organizationName
        );
        return AuthResponse.bearer(token, summary);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String generateUniqueSlug(String businessName) {
        String base = businessName.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (base.isBlank()) {
            base = "pg-business";
        }
        if (base.length() > 80) {
            base = base.substring(0, 80);
        }
        String candidate = base;
        int suffix = 1;
        while (organizationRepository.existsBySlug(candidate)) {
            candidate = base + "-" + suffix++;
        }
        return candidate;
    }
}
