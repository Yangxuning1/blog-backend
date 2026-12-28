package com.morrow.blog.user.service;

import com.morrow.blog.common.exception.BusinessException;
import com.morrow.blog.common.exception.ErrorCode;
import com.morrow.blog.user.entity.User;
import com.morrow.blog.user.mapper.UserMapper;
import com.morrow.blog.user.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    public UserVO getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);

        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在或登录已失效");
        }

        return UserVO.from(user);
    }
}