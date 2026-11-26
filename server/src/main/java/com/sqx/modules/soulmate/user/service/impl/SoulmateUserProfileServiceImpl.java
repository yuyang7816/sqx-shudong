package com.sqx.modules.soulmate.user.service.impl;

import com.sqx.common.exception.SqxException;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.app.service.UserService;
import com.sqx.modules.soulmate.auth.service.SoulmateAuthService;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.common.vo.UserMeVO;
import com.sqx.modules.soulmate.user.dto.UpdateUserProfileRequest;
import com.sqx.modules.soulmate.user.service.SoulmateUserProfileService;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户资料：昵称 / 头像
 */
@Service
public class SoulmateUserProfileServiceImpl implements SoulmateUserProfileService {

    @Autowired
    private UserService userService;
    @Autowired
    private SoulmateAuthService authService;

    @Override
    public UserMeVO getProfile(UserEntity user) {
        SoulmateResult<UserMeVO> result = authService.me(user);
        return result != null ? result.getData() : null;
    }

    @Override
    public UserMeVO updateProfile(UserEntity user, UpdateUserProfileRequest request) {
        if (user == null || user.getUserId() == null) {
            throw new SqxException("用户不存在");
        }
        if (request == null) {
            throw new SqxException("请求参数不能为空");
        }

        UserEntity update = new UserEntity();
        update.setUserId(user.getUserId());
        boolean changed = false;

        if (request.getNickname() != null) {
            String nickname = StringUtils.trimToEmpty(request.getNickname());
            if (StringUtils.isBlank(nickname)) {
                throw new SqxException("昵称不能为空");
            }
            if (nickname.length() > 20) {
                throw new SqxException("昵称最多 20 字");
            }
            update.setUserName(nickname);
            user.setUserName(nickname);
            changed = true;
        }

        if (request.getAvatar() != null) {
            String avatar = StringUtils.trimToEmpty(request.getAvatar());
            if (StringUtils.isBlank(avatar)) {
                throw new SqxException("头像不能为空");
            }
            update.setAvatar(avatar);
            user.setAvatar(avatar);
            changed = true;
        }

        if (!changed) {
            throw new SqxException("没有可更新的资料字段");
        }

        userService.updateById(update);
        SoulmateResult<UserMeVO> result = authService.me(user);
        return result != null ? result.getData() : null;
    }
}
