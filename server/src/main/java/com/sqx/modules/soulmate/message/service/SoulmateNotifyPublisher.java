package com.sqx.modules.soulmate.message.service;

/**
 * Soulmate 站内通知写入（系统/打赏/评价）
 */
public interface SoulmateNotifyPublisher {

    void publishSystem(Long userId, String role, String messageNo, String title, String preview, String linkRoute, String bizRef);

    void publishTip(Long userId, String role, String messageNo, String title, String preview, String linkRoute, String bizRef);

    void publishEval(Long userId, String role, String messageNo, String title, String preview, String linkRoute, String bizRef);
}
