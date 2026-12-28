package com.morrow.blog.auth.service;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.morrow.blog.auth.dto.LoginRequest;
import com.morrow.blog.auth.dto.RegisterRequest;
import com.morrow.blog.auth.vo.LoginResponse;
import com.morrow.blog.auth.vo.LoginResult;
import com.morrow.blog.common.exception.BusinessException;
import com.morrow.blog.common.exception.ErrorCode;
import com.morrow.blog.common.security.JwtUtil;
import com.morrow.blog.user.entity.User;
import com.morrow.blog.user.mapper.UserMapper;
import com.morrow.blog.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.morrow.blog.auth.entity.UserSession;
import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

//    注册
    public UserVO register(RegisterRequest request) {

        String username = request.getUsername().trim();
        String email = request.getEmail().trim();

//        查询用户名是否重复
        boolean usernameExists = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        ) > 0;

        if(usernameExists){
            throw new BusinessException(ErrorCode.CONFLICT, "用户已存在");
        }

//        查询邮箱是否已经注册账号
        boolean emailExists = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getEmail, email)
        ) > 0;
        if(emailExists){
            throw new BusinessException(ErrorCode.CONFLICT, "邮箱已被注册");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
//        注册时默认昵称为用户名
        user.setNickname(username);
//        默认性别保密
        user.setGender("SECRET");
//        默认role为user
        user.setRole("USER");
//        默认状态active
        user.setStatus("ACTIVE");

        try {
            userMapper.insert(user);
        }catch (DuplicateKeyException ex){
            throw new BusinessException(ErrorCode.CONFLICT, "用户名或邮箱已存在");
        }

        User saved = userMapper.selectById(user.getId());
        return UserVO.from(saved);
    }

    //    登录
    public LoginResult login(LoginRequest request, String ip, String userAgent) {
        String account = request.getUsername().trim();

//        查询用户信息
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, account)
                        .or()
                        .eq(User::getEmail, account)
        );

//        判断用户名是否存在，密码是否正确
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
//        检验账号是否被封禁
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "账号已被禁用");
        }

//        更新最后退出时间
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);

//        创建token
        String accessToken = jwtUtil.generateAccessToken(user);
        String refreshToken = refreshTokenService.create(user.getId(), ip, userAgent);

        LoginResponse response = new LoginResponse(
                accessToken,
                "Bearer",
                jwtUtil.getExpirationSeconds(),
                UserVO.from(user)
        );

        return new LoginResult(response, refreshToken);
    }

//  判断登录是否失效
    public LoginResult refresh(String rawRefreshToken, String ip, String userAgent) {
        UserSession session = refreshTokenService.findActive(rawRefreshToken);

        if (session == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "登录已过期，请重新登录");
        }

        User user = userMapper.selectById(session.getUserId());

        if (user == null || !"ACTIVE".equals(user.getStatus())) {
            refreshTokenService.revoke(rawRefreshToken);
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "登录已过期，请重新登录");
        }

        String newRefreshToken = refreshTokenService.rotate(session, ip, userAgent);
        String newAccessToken = jwtUtil.generateAccessToken(user);

        LoginResponse response = new LoginResponse(
                newAccessToken,
                "Bearer",
                jwtUtil.getExpirationSeconds(),
                UserVO.from(user)
        );

        return new LoginResult(response, newRefreshToken);
    }

    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }
}
