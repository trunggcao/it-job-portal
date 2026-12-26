package com.example.itjobportal.service;

import com.example.itjobportal.dto.AuthDTO;
import com.example.itjobportal.dto.PageResponse;
import com.example.itjobportal.dto.UserDTO;
import com.example.itjobportal.entity.User;
import com.example.itjobportal.enums.EUserRole;
import com.example.itjobportal.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public User toEnity(UserDTO userDTO){
        EUserRole assignedRole = resolveRegistrableRole(userDTO.getRole());
        return User.builder()
                .fullName(userDTO.getFullName())
                .email(userDTO.getEmail() != null ? userDTO.getEmail().trim() : null)
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .profileImageUrl(userDTO.getProfileImageUrl())
                .role(assignedRole)
                .isActive(false)
                .points(0)
                .build();
    }

    private EUserRole resolveRegistrableRole(EUserRole requestedRole) {
        if (requestedRole == EUserRole.ROLE_ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot self-register as ADMIN");
        }
        return requestedRole != null ? requestedRole : EUserRole.ROLE_CANDIDATE;
    }

    public  UserDTO toDTO(User user){
        boolean isCompanyActive = false;
        if (user.getCompany() != null) {

            isCompanyActive = user.getCompany().isActive();
        }
        return UserDTO.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .profileImageUrl(user.getProfileImageUrl())
                .role(user.getRole())
                .points(user.getPoints())
                .companyId(user.getCompany() != null ? user.getCompany().getId() : null)
                .companyIsAtive(isCompanyActive)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .isActive(user.getIsActive())
                .build();
    }

    public UserDTO registerUser(UserDTO userDTO){
        if (userDTO == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User payload must not be null");
        }
        User newUser = toEnity(userDTO);
        if (newUser.getEmail() != null && userRepository.findByEmail(newUser.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        newUser.setIsActive(false);
        newUser.setPoints(0);
        newUser.setActivationToken(UUID.randomUUID().toString());
        newUser = userRepository.save(newUser);

        //send activation email
        String baseFrontendUrl = resolvePrimaryFrontendUrl();
        String activationLink = baseFrontendUrl + "/activate?token=" + newUser.getActivationToken();
        String subject = "Xác nhận tài khoản IT Job Portal của bạn";
        String body = "Nhấn vào đường link bên dưới để tiến hành xác nhận tài khoản của bạn " + activationLink;
        emailService.sendEmail(newUser.getEmail(),subject,body);
        return toDTO(newUser);
    }

    private String resolvePrimaryFrontendUrl() {
        if (frontendUrl != null && !frontendUrl.isBlank()) {
            for (String raw : frontendUrl.split(",")) {
                String cleaned = raw.trim().replaceAll("/+$", "");
                if (!cleaned.isEmpty()) {
                    return cleaned;
                }
            }
        }
        return "http://localhost:3000";
    }

    @Transactional
    public boolean activeUser(String activationToken){
        if (activationToken == null || activationToken.isBlank()) {
            return false;
        }
        return userRepository.findByActivationToken(activationToken.trim())
                .map(user -> {
                    user.setIsActive(true);
                    user.setActivationToken(null);
                    userRepository.save(user);
                    return true;
                })
                .orElse(false);
    }

    public boolean isAccountActive(String email){
        return  userRepository.findByEmail(email)
                .map(User::getIsActive)
                .orElse(false);
    }

    public User getCurrentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("Profile not found with email: "+ authentication.getName()));
    }

    public UserDTO getPublicUser(String email){
        User currentUser = null;
        if (email == null ){
            currentUser = getCurrentUser();
        }else {
            currentUser = userRepository.findByEmail(email)
                    .orElseThrow(() -> new UsernameNotFoundException("Profile is not found with email: " + email));
        }

        return UserDTO.builder()
                .id(currentUser.getId())
                .fullName(currentUser.getFullName())
                .email(currentUser.getEmail())
                .profileImageUrl(currentUser.getProfileImageUrl())
                .role(currentUser.getRole())
                .points(currentUser.getPoints())
                .companyId(currentUser.getCompany() != null ? currentUser.getCompany().getId() : null)
                .createdAt(currentUser.getCreatedAt())
                .updatedAt(currentUser.getUpdatedAt())
                .isActive(currentUser.getIsActive())
                .build();
    }

    public Map<String, Object> authenticateAndGenerateToke(AuthDTO authDTO) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(authDTO.getEmail(),authDTO.getPassword()));
            //generate Token
            String token = jwtService.generateAccessToken(authDTO);
            return  Map.of(
                    "token",token,
                    "user", getPublicUser(authDTO.getEmail())
            );
        } catch (Exception e) {
            throw new RuntimeException("Invalid email or password");
        }
    }

    public UserDTO getMyProfile(){
        User myprofile = getCurrentUser();
        return toDTO(myprofile);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDTO> getUserByNameOrEmail(String keyword, int page, int size) {
        Pageable pageable = PageResponse.buildPageable(page, size);
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        Page<User> users = userRepository.getUserByNameOrEmail(normalizedKeyword, pageable);
        return PageResponse.from(users.map(this::toDTO));
    }

}
