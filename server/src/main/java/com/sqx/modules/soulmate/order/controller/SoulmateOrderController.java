package com.sqx.modules.soulmate.order.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.order.dto.CreateOrderRequest;
import com.sqx.modules.soulmate.order.service.SoulmateOrderService;
import com.sqx.modules.soulmate.order.vo.OrderDetailVO;
import com.sqx.modules.soulmate.order.vo.OrderListItemVO;
import com.sqx.modules.soulmate.order.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

/**
 * Soulmate 用户订单 REST（路径不含 context-path 前缀）
 */
@RestController
@RequestMapping("/orders")
@Api(value = "Soulmate订单", tags = {"Soulmate订单"})
public class SoulmateOrderController {

    @Autowired
    private SoulmateOrderService orderService;

    @PostMapping
    @Login
    @ApiOperation("创建订单（designated/blindbox/tip）")
    public SoulmateResult<OrderVO> createOrder(
            @LoginUser UserEntity user,
            @RequestBody CreateOrderRequest request,
            HttpServletRequest httpRequest) {
        return SoulmateResult.ok(orderService.createOrder(user.getUserId(), request, httpRequest));
    }

    @GetMapping
    @Login
    @ApiOperation("用户订单列表")
    public SoulmateResult<PageVo<OrderListItemVO>> listOrders(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderType) {
        return SoulmateResult.ok(orderService.listUserOrders(user.getUserId(), page, limit, status, orderType));
    }

    @GetMapping("/{orderId}")
    @Login
    @ApiOperation("用户订单详情")
    public SoulmateResult<OrderDetailVO> getOrderDetail(
            @LoginUser UserEntity user,
            @PathVariable("orderId") String orderId) {
        return SoulmateResult.ok(orderService.getUserOrderDetail(user.getUserId(), orderId));
    }

    @PostMapping("/{orderId}/cancel")
    @Login
    @ApiOperation("取消订单（仅 pending）")
    public SoulmateResult<OrderVO> cancelOrder(
            @LoginUser UserEntity user,
            @PathVariable("orderId") String orderId) {
        return SoulmateResult.ok(orderService.cancelUserOrder(user.getUserId(), orderId));
    }

    @PostMapping("/{orderId}/complete")
    @Login
    @ApiOperation("用户确认完成订单（仅 in_progress）")
    public SoulmateResult<OrderVO> completeOrder(
            @LoginUser UserEntity user,
            @PathVariable("orderId") String orderId) {
        return SoulmateResult.ok(orderService.completeUserOrder(user.getUserId(), orderId));
    }
}
