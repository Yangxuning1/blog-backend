package com.morrow.blog.user.vo;

import com.morrow.blog.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserVO {

//    把user返回给前端
    private Long id;
    private String username;
    private String email;
    private String nickname;
    private String avatarUrl;
    private String bio;
    private String gender;
    private String ipRegion;
    private String role;
    private String status;
    private LocalDateTime createdAt;

    public static UserVO from(User user) {
        return new UserVO(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getNickname(),
            user.getAvatarUrl(),
            user.getBio(),
            user.getGender(),
            user.getIpRegion(),
            user.getRole(),
            user.getStatus(),
            user.getCreatedAt()
        );
    }
}
