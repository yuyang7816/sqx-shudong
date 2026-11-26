package com.sqx.modules.soulmate.order.controller;

import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.order.service.SoulmateOrderService;
import com.sqx.modules.soulmate.order.vo.AdminOrderVO;
import com.sqx.modules.soulmate.order.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Soulmate 管理端订单 REST（Shiro 鉴权）
 */
@RestController
@RequestMapping("/admin/orders")
@Api(value = "Soulmate管理端订单", tags = {"Soulmate管理端订单"})
public class SoulmateAdminOrderController {

    @Autowired
    private SoulmateOrderService orderService;

    @GetMapping
    @ApiOperation("管理端订单列表（支持 orderType 筛选）")
    public SoulmateResult<PageVo<AdminOrderVO>> listAdminOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String customerName) {
        return SoulmateResult.ok(orderService.listAdminOrders(page, limit, orderType, status, orderNo, userId, customerName));
    }

    @PostMapping("/{orderNo}/cancel")
    @ApiOperation("管理端取消订单（仅 pending）")
    public SoulmateResult<OrderVO> cancelAdminOrder(@PathVariable("orderNo") String orderNo) {
        return SoulmateResult.ok(orderService.cancelAdminOrder(orderNo));
    }

    @PostMapping("/{orderNo}/refund")
    @ApiOperation("管理端退款（已支付订单）")
    public SoulmateResult<OrderVO> refundAdminOrder(@PathVariable("orderNo") String orderNo) {
        return SoulmateResult.ok(orderService.refundAdminOrder(orderNo));
    }
}
