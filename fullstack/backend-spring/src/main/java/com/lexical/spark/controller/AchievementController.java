package com.lexical.spark.controller;

import com.lexical.spark.entity.Achievement;
import com.lexical.spark.entity.UserAchievement;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.AchievementRepository;
import com.lexical.spark.repository.UserAchievementRepository;
import com.lexical.spark.util.ApiResponse;
import com.lexical.spark.security.AuthPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/achievements")
public class AchievementController {

    private final AchievementRepository achievementRepo;
    private final UserAchievementRepository userAchievementRepo;

    public AchievementController(AchievementRepository achievementRepo,
                                 UserAchievementRepository userAchievementRepo) {
        this.achievementRepo = achievementRepo;
        this.userAchievementRepo = userAchievementRepo;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(Authentication authentication) {
        Long userId = requireUserId(authentication);
        List<Achievement> achievements = achievementRepo.findAllByOrderBySortOrderAsc();
        List<UserAchievement> userRecords = userAchievementRepo.findByUserId(userId);

        Map<String, UserAchievement> recordMap = userRecords.stream()
                .collect(Collectors.toMap(UserAchievement::getAchievementId, r -> r, (a, b) -> a));

        List<Map<String, Object>> list = achievements.stream().map(a -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", a.getId());
            m.put("name", a.getName());
            m.put("description", a.getDescription());
            m.put("icon", a.getIcon());
            m.put("category", a.getCategory());
            m.put("rarity", a.getRarity());
            m.put("xp", a.getXp());
            m.put("requirement", a.getRequirement());
            m.put("sortOrder", a.getSortOrder());

            UserAchievement rec = recordMap.get(a.getId());
            if (rec != null) {
                m.put("state", rec.getState());
                m.put("progress", rec.getProgress());
                m.put("obtainedAt", rec.getObtainedAt());
            } else {
                m.put("state", "locked");
                m.put("progress", 0);
            }
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", list.size());
        return ApiResponse.success(data);
    }

    @PostMapping("/{achievementId}/unlock")
    public ApiResponse<UserAchievement> unlock(@PathVariable String achievementId,
                                               Authentication authentication) {
        Long userId = requireUserId(authentication);
        if (!achievementRepo.existsById(achievementId)) {
            throw BusinessException.notFound("成就不存在");
        }
        UserAchievement rec = userAchievementRepo.findByUserIdAndAchievementId(userId, achievementId)
                .orElseGet(() -> {
                    UserAchievement r = new UserAchievement();
                    r.setUserId(userId);
                    r.setAchievementId(achievementId);
                    return r;
                });
        rec.setState("unlocked");
        rec.setProgress(100);
        rec.setObtainedAt(java.time.LocalDateTime.now());
        return ApiResponse.success(userAchievementRepo.save(rec));
    }

    private Long requireUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthPrincipal principal)) {
            throw BusinessException.unauthorized("未登录");
        }
        return principal.getId();
    }
}
