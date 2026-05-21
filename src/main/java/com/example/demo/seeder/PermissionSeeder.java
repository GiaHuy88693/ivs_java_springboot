package com.example.demo.seeder;

import com.example.demo.model.Permission;
import com.example.demo.repository.PermissionRepository;
import com.example.demo.security.RequirePermission;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class PermissionSeeder implements ApplicationRunner {

    private final ApplicationContext applicationContext;
    private final PermissionRepository permissionRepository;

    @Override
    public void run(ApplicationArguments args) {
        log.info("========== [PermissionSeeder] Bat dau scan ==========");

        Map<String, Permission> discovered = new LinkedHashMap<>();

        Map<String, Object> controllers = applicationContext
                .getBeansWithAnnotation(RestController.class);

        for (Object controller : controllers.values()) {
            for (Method method : controller.getClass().getMethods()) {

                // Bước 1: Thử lấy annotation từ method
                RequirePermission annotation = method.getAnnotation(RequirePermission.class);

                // Bước 2: Fallback sang class nếu method không có
                if (annotation == null) {
                    annotation = controller.getClass().getAnnotation(RequirePermission.class);
                }

                // Bước 3: Cả hai đều null → public endpoint, bỏ qua
                if (annotation == null)
                    continue;

                String screenCode = annotation.screen();

                // Mỗi screen_code chỉ seed 1 lần
                if (discovered.containsKey(screenCode))
                    continue;

                String screenName = annotation.screenName().isBlank()
                        ? toFriendlyName(screenCode)
                        : annotation.screenName();

                Permission p = Permission.builder()
                        .screenCode(screenCode)
                        .screenName(screenName)
                        .module(annotation.module())
                        .description("Auto-seeded")
                        .build();

                discovered.put(screenCode, p);
            }
        }

        if (discovered.isEmpty()) {
            log.info("[PermissionSeeder] Khong tim thay @RequirePermission nao. Bo qua.");
            return;
        }

        log.info("[PermissionSeeder] Tim thay {} screen_code: {}", discovered.size(), discovered.keySet());

        int inserted = 0;
        int skipped = 0;

        for (Permission permission : discovered.values()) {
            if (permissionRepository.existsByScreenCode(permission.getScreenCode())) {
                log.debug("[PermissionSeeder] Da ton tai, bo qua: {}", permission.getScreenCode());
                skipped++;
            } else {
                permissionRepository.save(permission);
                log.info("[PermissionSeeder] Da seed: {} ({})", permission.getScreenCode(), permission.getScreenName());
                inserted++;
            }
        }

        log.info("========== [PermissionSeeder] Hoan tat — Inserted: {}, Skipped: {} ==========",
                inserted, skipped);
    }

    private String toFriendlyName(String screenCode) {
        String[] words = screenCode.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isBlank()) {
                sb.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1))
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }
}