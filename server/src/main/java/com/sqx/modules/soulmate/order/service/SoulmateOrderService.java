package com.sqx.modules.soulmate.order.service;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.order.dto.CreateOrderRequest;
import com.sqx.modules.soulmate.order.vo.AdminOrderVO;
import com.sqx.modules.soulmate.order.vo.OrderDetailVO;
import com.sqx.modules.soulmate.order.vo.OrderListItemVO;
import com.sqx.modules.soulmate.order.vo.OrderVO;
import com.sqx.modules.soulmate.order.vo.ShopOrderVO;

import javax.servlet.http.HttpServletRequest;

public interface SoulmateOrderService {

    OrderVO createOrder(Long userId, CreateOrderRequest request, HttpServletRequest httpRequest);

    PageVo<OrderListItemVO> listUserOrders(Long userId, int page, int limit, String status, String orderType);

    OrderDetailVO getUserOrderDetail(Long userId, String orderId);

    OrderVO cancelUserOrder(Long userId, String orderId);

    /** 用户确认完成（进行中 → 已完成） */
    OrderVO completeUserOrder(Long userId, String orderId);

    PageVo<ShopOrderVO> listShopOrders(Long staffUserId, int page, int limit, String status);

    ShopOrderVO getShopOrderDetail(Long staffUserId, String orderId);

    ShopOrderVO acceptShopOrder(Long staffUserId, String orderId);

    ShopOrderVO rejectShopOrder(Long staffUserId, String orderId);

    /** 店员确认完成（进行中 → 已完成） */
    ShopOrderVO completeShopOrder(Long staffUserId, String orderId);

    /**
     * 超时自动完成：接单后超过服务时长仍为进行中的订单。
     * @return 本次完成数量
     */
    int autoCompleteExpiredOrders();

    /**
     * 扫描未匹配的盲盒待接单，尝试自动接单。
     * @return 本次自动接单数量
     */
    int autoAcceptPendingBlindboxOrders();

    PageVo<AdminOrderVO> listAdminOrders(int page, int limit, String orderType, String status, String orderNo,
                                         Long userId, String customerName);

    OrderVO cancelAdminOrder(String orderNo);

    /** 管理端退款（已支付且未退款订单） */
    OrderVO refundAdminOrder(String orderNo);

    /** 店员端退款（已支付且未退款订单） */
    ShopOrderVO refundShopOrder(Long staffUserId, String orderId);

    /** 第三方支付成功：将 unpaid 订单履约 */
    void onCashPaySuccess(String orderNo);
}
