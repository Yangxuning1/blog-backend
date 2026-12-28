package com.morrow.blog.user.controller;

import com.morrow.blog.common.api.ApiResponse;
import com.morrow.blog.common.security.LoginUser;
import com.morrow.blog.user.service.UserService;
import com.morrow.blog.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ApiResponse<UserVO> me(@AuthenticationPrincipal LoginUser loginUser) {
        return ApiResponse.success(userService.getCurrentUser(loginUser.id()));
    }
}