package com.sqx.modules.soulmate.shop.interceptor;

import com.sqx.modules.app.interceptor.AuthorizationInterceptor;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.annotation.ShopAccess;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.shop.support.SoulmateShopAccessService;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 店员端权限拦截：配合 @ShopAccess，无 hasShopAccess 时返回 403
 */
@Component
public class ShopAccessInterceptor extends HandlerInterceptorAdapter {

    public static final String STAFF_PROFILE_KEY = "shopStaffProfile";

    @Autowired
    private SoulmateShopAccessService shopAccessService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        ShopAccess annotation = null;
        if (handler instanceof HandlerMethod) {
            annotation = ((HandlerMethod) handler).getMethodAnnotation(ShopAccess.class);
        }
        if (annotation == null) {
            return true;
        }

        Object userIdObj = request.getAttribute(AuthorizationInterceptor.USER_KEY);
        if (userIdObj == null) {
            throw new SoulmateBizException(HttpStatus.SC_UNAUTHORIZED, "未登录");
        }
        Long userId = Long.parseLong(String.valueOf(userIdObj));
        SoulmateStaffProfileEntity profile = shopAccessService.requireStaffProfile(userId);
        request.setAttribute(STAFF_PROFILE_KEY, profile);
        return true;
    }
}
