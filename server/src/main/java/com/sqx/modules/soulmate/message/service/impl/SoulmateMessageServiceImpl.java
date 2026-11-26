package com.sqx.modules.soulmate.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sqx.modules.chat.service.ChatContentService;
import com.sqx.modules.common.entity.CommonInfo;
import com.sqx.modules.common.service.CommonInfoService;
import com.sqx.modules.soulmate.auth.entity.SoulmateStaffProfileEntity;
import com.sqx.modules.soulmate.common.exception.SoulmateBizException;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.message.dao.SoulmateChatSessionDao;
import com.sqx.modules.soulmate.message.dao.SoulmateNotifyMessageDao;
import com.sqx.modules.soulmate.message.dto.ChatSessionRow;
import com.sqx.modules.soulmate.message.dto.MarkMessageReadRequest;
import com.sqx.modules.soulmate.message.entity.SoulmateChatSessionEntity;
import com.sqx.modules.soulmate.message.entity.SoulmateNotifyMessageEntity;
import com.sqx.modules.soulmate.message.service.SoulmateChatService;
import com.sqx.modules.soulmate.message.service.SoulmateMessageService;
import com.sqx.modules.soulmate.message.util.MessageFormatUtil;
import com.sqx.modules.soulmate.message.vo.AgreementRechargeCardVO;
import com.sqx.modules.soulmate.message.vo.AgreementVO;
import com.sqx.modules.soulmate.message.vo.ChatMessageVO;
import com.sqx.modules.soulmate.message.vo.ChatSessionVO;
import com.sqx.modules.soulmate.message.vo.MessageCategoryUnreadVO;
import com.sqx.modules.soulmate.message.vo.MessageCenterVO;
import com.sqx.modules.soulmate.message.vo.MessageItemVO;
import com.sqx.modules.soulmate.message.vo.MessageUnreadVO;
import com.sqx.modules.soulmate.shop.support.SoulmateShopAccessService;
import org.apache.commons.lang.StringUtils;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class SoulmateMessageServiceImpl implements SoulmateMessageService {

    private static final String ROLE_USER = "user";
    private static final String ROLE_SHOP = "shop";
    private static final String CAT_CHAT = "chat";
    private static final String CAT_SYSTEM = "system";
    private static final String CAT_TIP = "tip";
    private static final String CAT_EVAL = "eval";

    private static final Map<String, String> CATEGORY_LABELS = new HashMap<String, String>() {{
        put(CAT_CHAT, "私聊消息");
        put(CAT_SYSTEM, "系统通知");
        put(CAT_TIP, "打赏通知");
        put(CAT_EVAL, "评价通知");
    }};

    /** 每用户最短同步间隔，避免消息中心重复全量回填 */
    private static final long NOTIFY_SYNC_INTERVAL_MS = 90_000L;
    private final ConcurrentHashMap<Long, Long> lastNotifySyncAt = new ConcurrentHashMap<>();

    @Autowired
    private SoulmateChatSessionDao chatSessionDao;
    @Autowired
    private SoulmateNotifyMessageDao notifyMessageDao;
    @Autowired
    private SoulmateChatService chatService;
    @Autowired
    private ChatContentService chatContentService;
    @Autowired
    private SoulmateShopAccessService shopAccessService;
    @Autowired
    private CommonInfoService commonInfoService;

    @Override
    public MessageCenterVO getCenter(Long userId, String role) {
        // 统一用户收件箱，不再区分 shop/user 两套消息
        String normalizedRole = ROLE_USER;
        // 节流同步：避免每次打开消息中心都扫订单/评价/流水并 upsert
        syncNotifyMessagesIfNeeded(userId);

        MessageCenterVO vo = new MessageCenterVO();
        List<MessageCategoryUnreadVO> categories = buildCategoryUnread(userId, normalizedRole);
        vo.setCategories(categories);
        vo.setUnreadTotal(sumUnread(categories));

        List<MessageItemVO> preview = new ArrayList<>();
        preview.addAll(loadChatItems(userId, normalizedRole, 20));
        preview.addAll(loadNotifyItems(userId, normalizedRole, CAT_SYSTEM, 10));
        preview.addAll(loadNotifyItems(userId, normalizedRole, CAT_TIP, 10));
        preview.addAll(loadNotifyItems(userId, normalizedRole, CAT_EVAL, 10));
        preview.sort(Comparator.comparing(MessageItemVO::getSortAt, Comparator.nullsLast(Long::compareTo)).reversed());
        vo.setPreviewList(preview);
        return vo;
    }

    @Override
    public PageVo<MessageItemVO> listFeed(Long userId, String role, int page, int limit) {
        String normalizedRole = ROLE_USER;
        syncNotifyMessagesIfNeeded(userId);
        List<MessageItemVO> all = new ArrayList<>();
        all.addAll(loadChatItems(userId, normalizedRole, 200));
        all.addAll(loadNotifyItems(userId, normalizedRole, CAT_SYSTEM, 200));
        all.addAll(loadNotifyItems(userId, normalizedRole, CAT_TIP, 200));
        all.addAll(loadNotifyItems(userId, normalizedRole, CAT_EVAL, 200));
        all.sort(Comparator.comparing(MessageItemVO::getSortAt, Comparator.nullsLast(Long::compareTo)).reversed());
        int safePage = Math.max(page, 1);
        int safeLimit = Math.max(limit, 1);
        int from = Math.min((safePage - 1) * safeLimit, all.size());
        int to = Math.min(from + safeLimit, all.size());
        PageVo<MessageItemVO> pageVo = new PageVo<>();
        pageVo.setPage(safePage);
        pageVo.setLimit(safeLimit);
        pageVo.setTotal((long) all.size());
        pageVo.setList(all.subList(from, to));
        return pageVo;
    }

    @Override
    public MessageUnreadVO getUnread(Long userId, String role) {
        // 角标轮询热路径：只读计数，不做源表同步（通知在业务写入时 publish）
        String normalizedRole = ROLE_USER;
        MessageUnreadVO vo = new MessageUnreadVO();
        List<MessageCategoryUnreadVO> categories = buildCategoryUnread(userId, normalizedRole);
        vo.setCategories(categories);
        vo.setUnreadTotal(sumUnread(categories));
        return vo;
    }

    @Override
    public PageVo<MessageItemVO> listCategory(Long userId, String role, String category, int page, int limit) {
        String normalizedRole = ROLE_USER;
        String normalizedCategory = normalizeCategory(category);
        syncNotifyMessagesIfNeeded(userId);

        PageVo<MessageItemVO> pageVo = new PageVo<>();
        pageVo.setPage(page);
        pageVo.setLimit(limit);

        if (CAT_CHAT.equals(normalizedCategory)) {
            // 私聊：合并用户侧 + 店员侧会话，避免再拆两套消息入口
            PageVo<ChatSessionVO> sessions = listUnifiedChatSessions(userId, page, limit);
            pageVo.setTotal(sessions.getTotal());
            pageVo.setList(sessions.getList().stream().map(this::sessionToMessageItem).collect(Collectors.toList()));
            return pageVo;
        }

        int offset = Math.max(page - 1, 0) * limit;
        List<SoulmateNotifyMessageEntity> rows = notifyMessageDao.selectByCategory(
                userId, normalizedRole, normalizedCategory, offset, limit);
        pageVo.setTotal(notifyMessageDao.countByCategory(userId, normalizedRole, normalizedCategory));
        pageVo.setList(rows.stream().map(row -> toNotifyItem(row, normalizedCategory)).collect(Collectors.toList()));
        return pageVo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long userId, MarkMessageReadRequest request) {
        if (request == null) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "请求体不能为空");
        }
        String category = normalizeCategory(StringUtils.defaultIfBlank(request.getCategory(), CAT_SYSTEM));
        if (CAT_CHAT.equals(category)) {
            if (StringUtils.isBlank(request.getSessionId())) {
                throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "聊天已读须传 sessionId");
            }
            markChatSessionRead(userId, request.getSessionId());
            return;
        }
        if (request.getMessageIds() == null || request.getMessageIds().isEmpty()) {
            notifyMessageDao.markRead(userId, null, category);
        } else {
            notifyMessageDao.markRead(userId, request.getMessageIds(), category);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllRead(Long userId) {
        notifyMessageDao.markRead(userId, null, CAT_SYSTEM);
        notifyMessageDao.markRead(userId, null, CAT_TIP);
        notifyMessageDao.markRead(userId, null, CAT_EVAL);
        chatSessionDao.markAllChatReadForUser(userId);
    }

    @Override
    public AgreementVO getAgreement(String type) {
        String normalized = StringUtils.defaultIfBlank(type, "user").trim().toLowerCase();
        if (!"user".equals(normalized) && !"privacy".equals(normalized) && !"recharge".equals(normalized)) {
            normalized = "user";
        }
        AgreementVO vo = buildDefaultAgreement(normalized);
        CommonInfo cms = loadAgreementCms(normalized);
        if (cms != null) {
            if (StringUtils.isNotBlank(cms.getMin())) {
                vo.setTitle(cms.getMin());
            }
            if (StringUtils.isNotBlank(cms.getValue())) {
                vo.setHtmlContent(cms.getValue());
                String plain = stripHtml(cms.getValue());
                if ("privacy".equals(normalized)) {
                    vo.setPrivacyText(plain);
                } else if ("recharge".equals(normalized)) {
                    vo.setServiceDesc(plain);
                } else {
                    vo.setServiceDesc(plain);
                }
            }
            if (StringUtils.isNotBlank(cms.getCreateAt())) {
                vo.setUpdateDate(cms.getCreateAt().substring(0, Math.min(10, cms.getCreateAt().length())));
            }
        }
        return vo;
    }

    /** 每用户最短同步间隔，避免消息中心重复全量回填 */
    private void syncNotifyMessagesIfNeeded(Long userId) {
        if (userId == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Long last = lastNotifySyncAt.get(userId);
        if (last != null && now - last < NOTIFY_SYNC_INTERVAL_MS) {
            return;
        }
        lastNotifySyncAt.put(userId, now);
        syncNotifyMessages(userId, ROLE_USER);
    }

    private void syncNotifyMessages(Long userId, String role) {
        // tip/eval 已在业务写入时 publish；此处仅作历史回填 + 钱包流水系统通知
        syncTipMessages(userId, role);
        syncEvalMessages(userId, role);
        syncSystemMessages(userId, role);
    }

    private void syncTipMessages(Long userId, String role) {
        List<Map<String, Object>> rows = notifyMessageDao.selectTipSourceRows(userId, ROLE_USER, null);
        for (Map<String, Object> row : rows) {
            String orderNo = stringVal(row.get("orderNo"));
            if (StringUtils.isBlank(orderNo)) {
                continue;
            }
            Long senderId = parseLongId(row.get("userId"));
            Long staffUid = parseLongId(row.get("staffUserId"));
            boolean received = staffUid != null && staffUid.equals(userId);
            boolean sent = senderId != null && senderId.equals(userId);
            if (!received && !sent) {
                continue;
            }

            String customer = stringVal(row.get("customerName"));
            String gift = stringVal(row.get("giftName"));
            String tipMessage = stringVal(row.get("tipMessage"));
            int coins = parseCoinAmount(row.get("coinAmount"));
            boolean amountTip = isAmountTip(stringVal(row.get("tipMode")), gift);
            Date createdAt = parseDate(row.get("createdAt"));

            // 收到打赏（店员身份）与自己打赏，都进同一套 user 收件箱，用不同 messageNo 区分
            if (received) {
                upsertTipNotify(userId, "TIP-" + orderNo, orderNo, createdAt,
                        appendTipMessage(formatShopTipPreview(customer, gift, coins, amountTip), tipMessage),
                        "/pages/shop/earnings");
            }
            if (sent) {
                upsertTipNotify(userId, "TIP-U-" + orderNo, orderNo, createdAt,
                        appendTipMessage(formatUserTipPreview(gift, coins, amountTip), tipMessage),
                        "/pages/wallet/transactions");
            }
        }
    }

    private void upsertTipNotify(Long userId, String messageNo, String orderNo, Date createdAt,
                                 String preview, String linkRoute) {
        SoulmateNotifyMessageEntity entity = new SoulmateNotifyMessageEntity();
        entity.setMessageNo(messageNo);
        entity.setBizRef(orderNo);
        entity.setCategory(CAT_TIP);
        entity.setAudienceRole(ROLE_USER);
        entity.setUserId(userId);
        entity.setIsRead(0);
        entity.setCreatedAt(createdAt != null ? createdAt : new Date());
        entity.setTitle("打赏提醒");
        entity.setPreview(preview);
        entity.setLinkRoute(linkRoute);
        notifyMessageDao.upsertNotifyMessage(entity);
    }

    private boolean isAmountTip(String tipMode, String giftName) {
        if ("amount".equalsIgnoreCase(StringUtils.defaultString(tipMode).trim())) {
            return true;
        }
        String gift = StringUtils.defaultString(giftName).trim();
        return gift.endsWith("金币") || gift.matches("^\\d+金币$");
    }

    private String formatShopTipPreview(String customer, String gift, int coins, boolean amountTip) {
        String who = StringUtils.defaultIfBlank(customer, "用户");
        if (amountTip) {
            int amount = coins > 0 ? coins : parseCoinFromGiftLabel(gift);
            return "用户\"" + who + "\"打赏了您 " + amount + " 金币。";
        }
        return "用户\"" + who + "\"打赏了您一个\"" + StringUtils.defaultIfBlank(gift, "礼物") + "\"。";
    }

    private String formatUserTipPreview(String gift, int coins, boolean amountTip) {
        if (amountTip) {
            int amount = coins > 0 ? coins : parseCoinFromGiftLabel(gift);
            return "您已成功打赏 " + amount + " 金币，感谢您的支持";
        }
        return "您已成功送出一个\"" + StringUtils.defaultIfBlank(gift, "礼物") + "\"，感谢您的支持";
    }

    private String appendTipMessage(String preview, String tipMessage) {
        String msg = StringUtils.trimToEmpty(tipMessage);
        if (StringUtils.isBlank(msg)) {
            return preview;
        }
        return preview + " 留言：" + msg;
    }

    private int parseCoinFromGiftLabel(String gift) {
        if (StringUtils.isBlank(gift)) {
            return 0;
        }
        String digits = gift.replaceAll("[^0-9]", "");
        if (StringUtils.isBlank(digits)) {
            return 0;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void syncEvalMessages(Long userId, String role) {
        List<Map<String, Object>> rows = notifyMessageDao.selectEvalSourceRows(userId, ROLE_USER, null);
        for (Map<String, Object> row : rows) {
            String commentId = stringVal(row.get("commentId"));
            if (StringUtils.isBlank(commentId)) {
                continue;
            }
            Long senderId = parseLongId(row.get("userId"));
            Long staffUid = parseLongId(row.get("staffUserId"));
            boolean received = staffUid != null && staffUid.equals(userId);
            boolean sent = senderId != null && senderId.equals(userId);
            if (!received && !sent) {
                continue;
            }
            int score = parseInt(row.get("score"));
            SoulmateNotifyMessageEntity entity = new SoulmateNotifyMessageEntity();
            entity.setMessageNo((received ? "EVAL-R-" : "EVAL-U-") + commentId);
            entity.setBizRef(commentId);
            entity.setCategory(CAT_EVAL);
            entity.setAudienceRole(ROLE_USER);
            entity.setUserId(userId);
            entity.setIsRead(0);
            entity.setCreatedAt(parseDateTime(stringVal(row.get("createTime"))));
            entity.setTitle("评价通知");
            if (received) {
                String userName = stringVal(row.get("userName"));
                entity.setPreview("用户\"" + userName + "\"给您" + score + "星评价");
                entity.setLinkRoute("/pages/evaluation/center?role=shop");
            } else {
                entity.setPreview("您的" + score + "星评价已提交");
                entity.setLinkRoute("/pages/evaluation/center");
            }
            notifyMessageDao.upsertNotifyMessage(entity);
        }
    }

    private void syncSystemMessages(Long userId, String role) {
        // 脏数据清理不走热路径（曾用 LIKE 全表扫），仅回填充值/消费/退款系统通知
        List<Map<String, Object>> rows = notifyMessageDao.selectSystemSourceRows(userId, ROLE_USER);
        for (Map<String, Object> row : rows) {
            String detailId = stringVal(row.get("detailId"));
            SoulmateNotifyMessageEntity entity = new SoulmateNotifyMessageEntity();
            entity.setMessageNo("SYS-" + detailId);
            entity.setBizRef(detailId);
            entity.setCategory(CAT_SYSTEM);
            entity.setAudienceRole(ROLE_USER);
            entity.setUserId(userId);
            entity.setIsRead(0);
            entity.setCreatedAt(parseDateTime(stringVal(row.get("createTime"))));
            entity.setTitle(StringUtils.defaultIfBlank(stringVal(row.get("title")), "系统通知"));
            String rawContent = stringVal(row.get("content"));
            String preview = MessageFormatUtil.humanizePreview(rawContent);
            if (StringUtils.isBlank(preview)) {
                preview = "您有一条新的系统通知";
            }
            entity.setPreview(preview);
            entity.setLinkRoute("/pages/wallet/transactions");
            notifyMessageDao.upsertNotifyMessage(entity);
        }
    }

    private List<MessageCategoryUnreadVO> buildCategoryUnread(Long userId, String role) {
        Map<String, Integer> notifyUnread = new HashMap<>();
        List<Map<String, Object>> grouped = notifyMessageDao.countUnreadGroupByCategory(userId, ROLE_USER);
        if (grouped != null) {
            for (Map<String, Object> row : grouped) {
                String cat = stringVal(row.get("category"));
                if (StringUtils.isBlank(cat)) {
                    continue;
                }
                notifyUnread.put(cat, parseInt(row.get("unreadCount")));
            }
        }
        List<MessageCategoryUnreadVO> list = new ArrayList<>();
        for (String type : Arrays.asList(CAT_CHAT, CAT_SYSTEM, CAT_TIP, CAT_EVAL)) {
            MessageCategoryUnreadVO item = new MessageCategoryUnreadVO();
            item.setType(type);
            item.setLabel(CATEGORY_LABELS.get(type));
            if (CAT_CHAT.equals(type)) {
                item.setUnreadCount(countUnifiedChatUnread(userId));
            } else {
                Integer count = notifyUnread.get(type);
                item.setUnreadCount(count != null ? count : 0);
            }
            list.add(item);
        }
        return list;
    }

    private int countUnifiedChatUnread(Long userId) {
        int total = chatSessionDao.countUnreadChat(userId, ROLE_USER, null);
        SoulmateStaffProfileEntity staff = shopAccessService.findActiveStaffProfile(userId);
        if (staff != null) {
            total += chatSessionDao.countUnreadChat(userId, ROLE_SHOP, null);
        }
        return total;
    }

    private int sumUnread(List<MessageCategoryUnreadVO> categories) {
        if (categories == null || categories.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (MessageCategoryUnreadVO item : categories) {
            if (item != null) {
                total += item.getUnreadCount();
            }
        }
        return total;
    }

    private PageVo<ChatSessionVO> listUnifiedChatSessions(Long userId, int page, int limit) {
        return listUnifiedChatSessions(userId, page, limit, 100);
    }

    private PageVo<ChatSessionVO> listUnifiedChatSessions(Long userId, int page, int limit, int fetchLimit) {
        int safeFetch = Math.max(1, Math.min(fetchLimit, 100));
        PageVo<ChatSessionVO> userSessions = chatService.listSessions(userId, ROLE_USER, null, 1, safeFetch);
        List<ChatSessionVO> merged = new ArrayList<>(userSessions.getList() != null ? userSessions.getList() : Collections.emptyList());
        SoulmateStaffProfileEntity staff = shopAccessService.findActiveStaffProfile(userId);
        if (staff != null) {
            PageVo<ChatSessionVO> shopSessions = chatService.listSessions(userId, ROLE_SHOP, null, 1, safeFetch);
            if (shopSessions.getList() != null) {
                merged.addAll(shopSessions.getList());
            }
        }
        // 同一对聊天对象可能因多笔订单产生多条 session，底层共用 chat_conversation，需按会话去重
        merged = dedupeSessionsByConversation(merged);
        merged.sort(Comparator.comparing(ChatSessionVO::getSortAt, Comparator.nullsLast(Long::compareTo)).reversed());
        int safePage = Math.max(page, 1);
        int safeLimit = Math.max(limit, 1);
        int from = Math.min((safePage - 1) * safeLimit, merged.size());
        int to = Math.min(from + safeLimit, merged.size());
        PageVo<ChatSessionVO> pageVo = new PageVo<>();
        pageVo.setPage(safePage);
        pageVo.setLimit(safeLimit);
        pageVo.setTotal((long) merged.size());
        pageVo.setList(merged.subList(from, to));
        return pageVo;
    }

    /** 按底层会话 / 对方去重，保留最近活跃的一条 */
    private List<ChatSessionVO> dedupeSessionsByConversation(List<ChatSessionVO> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, ChatSessionVO> best = new HashMap<>();
        List<String> order = new ArrayList<>();
        for (ChatSessionVO s : sessions) {
            if (s == null) {
                continue;
            }
            String key = conversationDedupeKey(s);
            ChatSessionVO exist = best.get(key);
            if (exist == null) {
                best.put(key, s);
                order.add(key);
                continue;
            }
            if (compareSortAt(s.getSortAt(), exist.getSortAt()) > 0) {
                best.put(key, s);
            }
        }
        List<ChatSessionVO> result = new ArrayList<>(order.size());
        for (String key : order) {
            result.add(best.get(key));
        }
        return result;
    }

    private String conversationDedupeKey(ChatSessionVO s) {
        if (s.getChatConversationId() != null) {
            return "c:" + s.getChatConversationId();
        }
        if (StringUtils.isNotBlank(s.getPeerUserId())) {
            return "p:" + s.getPeerUserId();
        }
        return "s:" + StringUtils.defaultString(s.getSessionId());
    }

    private int compareSortAt(Long a, Long b) {
        long left = a != null ? a : 0L;
        long right = b != null ? b : 0L;
        return Long.compare(left, right);
    }

    private List<MessageItemVO> loadChatItems(Long userId, String role, int limit) {
        int fetch = Math.min(Math.max(limit * 2, limit), 40);
        PageVo<ChatSessionVO> sessions = listUnifiedChatSessions(userId, 1, limit, fetch);
        List<MessageItemVO> items = new ArrayList<>();
        if (sessions.getList() != null) {
            for (ChatSessionVO session : sessions.getList()) {
                items.add(sessionToMessageItem(session));
            }
        }
        return items;
    }

    private List<MessageItemVO> loadNotifyItems(Long userId, String role, String category, int limit) {
        List<SoulmateNotifyMessageEntity> rows = notifyMessageDao.selectByCategory(userId, role, category, 0, limit);
        return rows.stream().map(row -> toNotifyItem(row, category)).collect(Collectors.toList());
    }

    private MessageItemVO sessionToMessageItem(ChatSessionVO session) {
        MessageItemVO item = new MessageItemVO();
        item.setId(session.getSessionId());
        item.setType(CAT_CHAT);
        item.setTitle(session.getPeerName());
        item.setPreview(session.getPreview());
        item.setTime(session.getTime());
        item.setUnread(session.getUnread() != null && session.getUnread() > 0);
        item.setOrderId(session.getOrderId());
        item.setStaffId(session.getStaffId());
        item.setAvatar(session.getPeerAvatar());
        item.setSortAt(session.getSortAt());
        item.setChatRole(StringUtils.defaultIfBlank(session.getRole(), ROLE_USER));
        return item;
    }

    private MessageItemVO sessionRowToItem(ChatSessionRow row) {
        MessageItemVO item = new MessageItemVO();
        item.setId(row.getSessionNo());
        item.setType(CAT_CHAT);
        item.setTitle(row.getPeerName());
        item.setPreview(MessageFormatUtil.previewFromLegacyType(row.getLastMessageType(), row.getLastContent()));
        item.setTime(MessageFormatUtil.formatDisplayTime(row.getLastMessageTime()));
        item.setSortAt(MessageFormatUtil.parseToMillis(row.getLastMessageTime()));
        item.setUnread(row.getUnreadCount() != null && row.getUnreadCount() > 0);
        item.setOrderId(row.getOrderNo());
        item.setStaffId(row.getStaffNo());
        item.setAvatar(row.getPeerAvatar());
        return item;
    }

    private MessageItemVO toNotifyItem(SoulmateNotifyMessageEntity row, String category) {
        MessageItemVO item = new MessageItemVO();
        item.setId(row.getMessageNo());
        item.setType(category);
        item.setTitle(row.getTitle());
        item.setPreview(MessageFormatUtil.humanizePreview(row.getPreview()));
        item.setTime(MessageFormatUtil.formatDisplayTime(row.getCreatedAt()));
        item.setSortAt(row.getCreatedAt() != null ? row.getCreatedAt().getTime() : 0L);
        item.setUnread(row.getIsRead() == null || row.getIsRead() == 0);
        item.setLinkRoute(row.getLinkRoute());
        applyNotifyIcon(item, category);
        return item;
    }

    private void applyNotifyIcon(MessageItemVO item, String category) {
        if (CAT_SYSTEM.equals(category)) {
            item.setIcon("bell-fill");
            item.setIconColor("#26A69A");
            item.setIconBg("#E8F8F5");
        } else if (CAT_TIP.equals(category)) {
            item.setIcon("gift-fill");
            item.setIconColor("#FF6B9D");
            item.setIconBg("#FFF0F5");
        } else if (CAT_EVAL.equals(category)) {
            item.setIcon("star-fill");
            item.setIconColor("#FFB800");
            item.setIconBg("#FFF8E6");
        }
    }

    private void markChatSessionRead(Long userId, String sessionId) {
        SoulmateChatSessionEntity session = chatSessionDao.selectOne(new QueryWrapper<SoulmateChatSessionEntity>()
                .eq("session_no", sessionId)
                .and(w -> w.eq("user_id", userId).or().eq("staff_user_id", userId))
                .last("LIMIT 1"));
        if (session == null) {
            throw new SoulmateBizException(HttpStatus.SC_NOT_FOUND, "会话不存在");
        }
        chatContentService.updateChatContentStatusByUserIdAndChatId(userId, session.getChatConversationId());
    }

    private AgreementVO buildDefaultAgreement(String type) {
        AgreementVO vo = new AgreementVO();
        if ("privacy".equals(type)) {
            vo.setTitle("隐私协议");
            vo.setIntro("我们重视并保护您的个人隐私，请仔细阅读以下内容。");
            vo.setPrivacyText("平台将严格保护用户的个人隐私信息，非法律要求或用户授权，不会向第三方泄露。");
            vo.setHtmlContent("<p>平台将严格保护用户的个人隐私信息，非法律要求或用户授权，不会向第三方泄露。</p>");
            vo.setVersion("v2.1");
            vo.setUpdateDate("2024-05-20");
            vo.setConductRules(Collections.emptyList());
            vo.setRechargeCards(Collections.emptyList());
            return vo;
        }
        if ("recharge".equals(type)) {
            vo.setTitle("充值协议");
            vo.setIntro("请在充值前仔细阅读以下条款。");
            vo.setServiceDesc("充值金币仅用于平台内消费，不支持提现或转赠他人。请根据自身经济能力理性消费。");
            vo.setHtmlContent("<p>充值金币仅用于平台内消费，不支持提现或转赠他人。请根据自身经济能力理性消费，未成年人请在监护人指导下使用。</p>");
            vo.setVersion("v2.1");
            vo.setUpdateDate("2024-05-20");
            vo.setConductRules(Collections.emptyList());
            vo.setRechargeCards(Collections.emptyList());
            return vo;
        }
        vo.setTitle("用户协议");
        vo.setIntro("欢迎您使用星尘树洞平台服务。在您注册或使用本平台之前，请务必仔细阅读并充分理解本协议各项条款。");
        vo.setServiceDesc("星尘树洞是一款提供情感陪伴、盲盒匹配、表白墙互动的社交平台。用户可以通过平台选择心仪的店员进行文字、语音或视频形式的情感交流。");
        vo.setHtmlContent("<p>星尘树洞是一款提供情感陪伴、盲盒匹配、表白墙互动的社交平台。用户可以通过平台选择心仪的店员进行文字、语音或视频形式的情感交流。</p>");
        vo.setConductRules(Arrays.asList(
                "遵守国家法律法规，不发布违法违规、色情低俗内容。",
                "禁止私下交易，所有消费必须通过平台完成。",
                "尊重他人隐私，不得恶意骚扰或泄露他人信息。"
        ));
        AgreementRechargeCardVO c1 = new AgreementRechargeCardVO();
        c1.setId("rc1");
        c1.setTitle("站内限制");
        c1.setDesc("充值金币仅用于平台内消费，不支持提现或转赠他人。");
        AgreementRechargeCardVO c2 = new AgreementRechargeCardVO();
        c2.setId("rc2");
        c2.setTitle("理性消费");
        c2.setDesc("请根据自身经济能力理性消费，未成年人请在监护人指导下使用。");
        vo.setRechargeCards(Arrays.asList(c1, c2));
        vo.setVersion("v2.1");
        vo.setUpdateDate("2024-05-20");
        return vo;
    }

    /**
     * CMS 来源（管理端「协议配置」condition_from=xieyi）：
     * user → 177；privacy → 176；recharge → 820
     */
    private CommonInfo loadAgreementCms(String type) {
        if ("privacy".equals(type)) {
            return firstNonEmptyCms(176);
        }
        if ("recharge".equals(type)) {
            return firstNonEmptyCms(820);
        }
        return firstNonEmptyCms(177);
    }

    private CommonInfo firstNonEmptyCms(int... types) {
        for (int type : types) {
            CommonInfo cms = commonInfoService.findOne(type);
            if (cms != null && StringUtils.isNotBlank(cms.getValue())) {
                return cms;
            }
        }
        return null;
    }

    private String stripHtml(String html) {
        if (html == null) {
            return "";
        }
        return html.replaceAll("<[^>]+>", "").replace("&nbsp;", " ").trim();
    }

    private String normalizeRole(String role) {
        return ROLE_SHOP.equalsIgnoreCase(StringUtils.defaultString(role)) ? ROLE_SHOP : ROLE_USER;
    }

    private String normalizeCategory(String category) {
        String c = StringUtils.defaultIfBlank(category, CAT_CHAT).trim().toLowerCase();
        if (!Arrays.asList(CAT_CHAT, CAT_SYSTEM, CAT_TIP, CAT_EVAL).contains(c)) {
            throw new SoulmateBizException(HttpStatus.SC_BAD_REQUEST, "不支持的消息分类: " + category);
        }
        return c;
    }

    private String stringVal(Object val) {
        return val == null ? "" : String.valueOf(val);
    }

    private Long parseLongId(Object val) {
        if (val == null) {
            return null;
        }
        if (val instanceof Number) {
            return ((Number) val).longValue();
        }
        String text = stringVal(val).trim();
        if (StringUtils.isBlank(text)) {
            return null;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseCoinAmount(Object val) {
        if (val == null) {
            return 0;
        }
        if (val instanceof Number) {
            return ((Number) val).intValue();
        }
        String text = stringVal(val).trim();
        if (StringUtils.isBlank(text)) {
            return 0;
        }
        try {
            if (text.contains(".")) {
                return (int) Double.parseDouble(text);
            }
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int parseInt(Object val) {
        try {
            return Integer.parseInt(stringVal(val));
        } catch (NumberFormatException e) {
            return 5;
        }
    }

    private Date parseDate(Object val) {
        if (val instanceof Date) {
            return (Date) val;
        }
        return parseDateTime(stringVal(val));
    }

    private Date parseDateTime(String text) {
        if (StringUtils.isBlank(text)) {
            return new Date();
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(text);
        } catch (Exception e) {
            return new Date();
        }
    }
}
