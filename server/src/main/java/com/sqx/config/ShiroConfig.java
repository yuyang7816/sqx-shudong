package com.sqx.config;

import com.sqx.modules.sys.oauth2.OAuth2Filter;
import com.sqx.modules.sys.oauth2.OAuth2Realm;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.spring.LifecycleBeanPostProcessor;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shiro配置
 *
 */
@Configuration
public class ShiroConfig {

    @Bean("securityManager")
    public SecurityManager securityManager(OAuth2Realm oAuth2Realm) {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(oAuth2Realm);
        securityManager.setRememberMeManager(null);
        return securityManager;
    }

    @Bean("shiroFilter")
    public ShiroFilterFactoryBean shiroFilter(SecurityManager securityManager) {
        ShiroFilterFactoryBean shiroFilter = new ShiroFilterFactoryBean();
        shiroFilter.setSecurityManager(securityManager);

        //oauth过滤
        Map<String, Filter> filters = new HashMap<>();
        filters.put("oauth2", new OAuth2Filter());
        shiroFilter.setFilters(filters);

        Map<String, String> filterMap = new LinkedHashMap<>();
        filterMap.put("/webjars/**", "anon");
        filterMap.put("/druid/**", "anon");
        filterMap.put("/roomChatSocket/**", "anon");
        filterMap.put("/app/wxPay/notifyJsApi", "anon");
        filterMap.put("/app/wxPay/notifyMp", "anon");
        filterMap.put("/app/wxPay/notify", "anon");
        filterMap.put("/app/aliPay/notifyApp", "anon");
        filterMap.put("/app/**", "anon");
        filterMap.put("/activity/**", "anon");
        filterMap.put("/banner/**", "anon");
        filterMap.put("/courseClassification/selectCourseClassification", "anon");
        filterMap.put("/sys/login", "anon");
        filterMap.put("/swagger/**", "anon");
        filterMap.put("/v2/api-docs", "anon");
        filterMap.put("/swagger-ui.html", "anon");
        filterMap.put("/swagger-resources/**", "anon");
        filterMap.put("/captcha.jpg", "anon");
        filterMap.put("/chatSocket/**", "anon");
        filterMap.put("/websocket/**", "anon");
        filterMap.put("/search/**", "anon");
        filterMap.put("/alioss/**","anon");
        // Soulmate C 端：统一走 AuthorizationInterceptor + @Login（App JWT），
        // 不可走 oauth2（oauth2 校验的是后台 sys_user_token，会把 App JWT 误判为失效）
        filterMap.put("/auth/**", "anon");
        filterMap.put("/staffs/**", "anon");
        filterMap.put("/staff/**", "anon");
        filterMap.put("/confessions/**", "anon");
        filterMap.put("/tips/**", "anon");
        filterMap.put("/common/**", "anon");
        filterMap.put("/help/**", "anon");
        filterMap.put("/share/**", "anon");
        filterMap.put("/wallet/**", "anon");
        filterMap.put("/orders/**", "anon");
        filterMap.put("/favorites/**", "anon");
        filterMap.put("/shop/**", "anon");
        filterMap.put("/staff-applications/**", "anon");
        filterMap.put("/feedbacks/**", "anon");
        filterMap.put("/reviews/**", "anon");
        filterMap.put("/messages/**", "anon");
        filterMap.put("/chats/**", "anon");
        filterMap.put("/user/**", "anon");
        // 后台 /admin/**、/sys/** 等仍走 oauth2
        filterMap.put("/**", "oauth2");
        shiroFilter.setFilterChainDefinitionMap(filterMap);

        return shiroFilter;
    }

    @Bean("lifecycleBeanPostProcessor")
    public LifecycleBeanPostProcessor lifecycleBeanPostProcessor() {
        return new LifecycleBeanPostProcessor();
    }

    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor(SecurityManager securityManager) {
        AuthorizationAttributeSourceAdvisor advisor = new AuthorizationAttributeSourceAdvisor();
        advisor.setSecurityManager(securityManager);
        return advisor;
    }

}
