package com.sqx.modules.soulmate.message.service.impl;

import com.sqx.modules.soulmate.message.dao.SoulmateNotifyMessageDao;
import com.sqx.modules.soulmate.message.entity.SoulmateNotifyMessageEntity;
import com.sqx.modules.soulmate.message.service.SoulmateNotifyPublisher;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class SoulmateNotifyPublisherImpl implements SoulmateNotifyPublisher {

    private static final String ROLE_USER = "user";
    private static final String CAT_SYSTEM = "system";
    private static final String CAT_TIP = "tip";
    private static final String CAT_EVAL = "eval";

    @Autowired
    private SoulmateNotifyMessageDao notifyMessageDao;

    @Override
    public void publishSystem(Long userId, String role, String messageNo, String title, String preview,
                              String linkRoute, String bizRef) {
        publish(userId, role, CAT_SYSTEM, messageNo, title, preview, linkRoute, bizRef);
    }

    @Override
    public void publishTip(Long userId, String role, String messageNo, String title, String preview,
                           String linkRoute, String bizRef) {
        publish(userId, role, CAT_TIP, messageNo, title, preview, linkRoute, bizRef);
    }

    @Override
    public void publishEval(Long userId, String role, String messageNo, String title, String preview,
                            String linkRoute, String bizRef) {
        publish(userId, role, CAT_EVAL, messageNo, title, preview, linkRoute, bizRef);
    }

    private void publish(Long userId, String role, String category, String messageNo, String title,
                         String preview, String linkRoute, String bizRef) {
        if (userId == null || StringUtils.isBlank(messageNo)) {
            return;
        }
        SoulmateNotifyMessageEntity entity = new SoulmateNotifyMessageEntity();
        entity.setMessageNo(messageNo);
        entity.setUserId(userId);
        entity.setAudienceRole(StringUtils.defaultIfBlank(role, ROLE_USER));
        entity.setCategory(category);
        entity.setTitle(StringUtils.defaultIfBlank(title, "系统通知"));
        entity.setPreview(StringUtils.defaultIfBlank(preview, "您有一条新通知"));
        entity.setLinkRoute(StringUtils.defaultString(linkRoute));
        entity.setBizRef(StringUtils.defaultString(bizRef));
        entity.setIsRead(0);
        entity.setCreatedAt(new Date());
        notifyMessageDao.upsertNotifyMessage(entity);
    }
}
