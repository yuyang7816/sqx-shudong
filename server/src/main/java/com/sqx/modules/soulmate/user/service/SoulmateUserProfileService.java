package com.sqx.modules.soulmate.user.service;

import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.UserMeVO;
import com.sqx.modules.soulmate.user.dto.UpdateUserProfileRequest;

/**
 * 用户资料
 */
public interface SoulmateUserProfileService {

    UserMeVO getProfile(UserEntity user);

    UserMeVO updateProfile(UserEntity user, UpdateUserProfileRequest request);
}
