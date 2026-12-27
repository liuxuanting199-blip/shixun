package com.lexical.spark.service;

import com.lexical.spark.entity.User;
import com.lexical.spark.entity.UserProfile;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.DiagnosticSessionRepository;
import com.lexical.spark.repository.UserProfileRepository;
import com.lexical.spark.repository.UserRepository;
import com.lexical.spark.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class AuthService {
    private static final Pattern USERNAME = Pattern.compile("^[\\p{L}\\p{N}_-]{3,50}$");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final DiagnosticSessionRepository diagnosticSessionRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       UserProfileRepository profileRepository,
                       DiagnosticSessionRepository diagnosticSessionRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.diagnosticSessionRepository = diagnosticSessionRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /** 邮箱可选；未提供时保持为空，不创建可被误认为真实地址的占位邮箱。 */
    @Transactional
    public Map<String, Object> register(String username, String email, String password) {
        username = username == null ? "" : username.strip();
        if (!USERNAME.matcher(username).matches()) {
            throw BusinessException.badRequest("用户名须为 3-50 位字母、数字、下划线或连字符");
        }
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw BusinessException.badRequest("密码长度须为 8-72 位");
        }
        if (userRepository.existsByUsername(username)) {
            throw BusinessException.badRequest("用户名已被占用");
        }

        String finalEmail = (email == null || email.isBlank()) ? null : email.trim().toLowerCase(Locale.ROOT);
        if (finalEmail != null && !EMAIL.matcher(finalEmail).matches()) {
            throw BusinessException.badRequest("邮箱格式不正确");
        }

        // 如果传了 email, 检查是否已被注册
        if (finalEmail != null && userRepository.existsByEmail(finalEmail)) {
            throw BusinessException.badRequest("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(finalEmail);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setStatus(1);
        user.setCefrLevel("A2");
        user = userRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUserId(user.getId());
        profile.setDisplayName(username);
        profile.setNativeLanguage("zh-CN");
        profile.setTargetLanguage("en");
        profile.setSubscriptionType("free");
        profile.setDailyWordGoal(10);
        profile.setDailyStudyGoalMinutes(20);
        profile.setReadingAbility(0);
        profile.setListeningAbility(0);
        profile.setSpeakingAbility(0);
        profile.setWritingAbility(0);
        profile.setVocabularyMastered(0);
        profile.setTotalChaptersCompleted(0);
        profile.setTotalStoriesCompleted(0);
        profile.setWeeklyStudyGoalDays(5);
        profile.setStreakGoalDays(7);
        profile.setReminderTime("20:00");
        profileRepository.save(profile);

        String token = jwtUtil.generateToken(user.getId(), "user", "user");

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", toSafeMap(user));
        return result;
    }

    public Map<String, Object> login(String identifier, String password) {
        String normalizedIdentifier = identifier == null ? "" : identifier.strip();
        User user = userRepository.findByUsername(normalizedIdentifier)
                .or(() -> userRepository.findByEmail(normalizedIdentifier))
                .orElseThrow(() -> BusinessException.unauthorized("账号或密码错误"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw BusinessException.unauthorized("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw BusinessException.unauthorized("账号当前不可用");
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getId(), "user", "user");

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", toSafeMap(user));
        return result;
    }

    public Map<String, Object> me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.unauthorized("用户不存在"));
        return toSafeMap(user);
    }

    private Map<String, Object> toSafeMap(User u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getId());
        m.put("username", u.getUsername());
        m.put("email", u.getEmail());
        m.put("avatarUrl", u.getAvatarUrl());
        m.put("cefrLevel", u.getCefrLevel());
        // A registration-time default level is only a starting point, never an assessment result.
        m.put("diagnosticCompleted", diagnosticSessionRepository.existsByUserId(u.getId()));
        m.put("status", u.getStatus());
        m.put("totalStudyHours", u.getTotalStudyHours());
        m.put("currentStreak", u.getCurrentStreak());
        m.put("longestStreak", u.getLongestStreak());
        m.put("lastLoginAt", u.getLastLoginAt());
        m.put("createdAt", u.getCreatedAt());
        m.put("updatedAt", u.getUpdatedAt());
        return m;
    }
}
