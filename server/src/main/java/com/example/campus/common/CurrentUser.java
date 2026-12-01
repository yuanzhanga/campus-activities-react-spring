package com.example.campus.common;

import com.example.campus.user.UserEntity;
import com.example.campus.user.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
    public static final String SESSION_USER_ID = "CAMPUS_USER_ID";

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserEntity require(HttpSession session) {
        Object value = session.getAttribute(SESSION_USER_ID);
        if (!(value instanceof Long userId)) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        return userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "登录用户不存在"));
    }

    public void requireRole(UserEntity user, UserEntity.Role... roles) {
        for (UserEntity.Role role : roles) {
            if (user.getRole() == role) {
                return;
            }
        }
        throw new BusinessException(HttpStatus.FORBIDDEN, "当前账号没有该操作权限");
    }
}
