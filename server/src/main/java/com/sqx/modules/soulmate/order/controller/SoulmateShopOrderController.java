package com.sqx.modules.soulmate.order.controller;

import com.sqx.modules.app.annotation.Login;
import com.sqx.modules.app.annotation.LoginUser;
import com.sqx.modules.app.entity.UserEntity;
import com.sqx.modules.soulmate.common.annotation.ShopAccess;
import com.sqx.modules.soulmate.common.vo.PageVo;
import com.sqx.modules.soulmate.common.vo.SoulmateResult;
import com.sqx.modules.soulmate.order.service.SoulmateOrderService;
import com.sqx.modules.soulmate.order.vo.ShopOrderVO;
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
 * Soulmate 店员订单 REST
 */
@RestController
@RequestMapping("/shop/orders")
@Api(value = "Soulmate店员订单", tags = {"Soulmate店员订单"})
public class SoulmateShopOrderController {

    @Autowired
    private SoulmateOrderService orderService;

    @GetMapping
    @Login
    @ShopAccess
    @ApiOperation("店员订单列表")
    public SoulmateResult<PageVo<ShopOrderVO>> listShopOrders(
            @LoginUser UserEntity user,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String status) {
        return SoulmateResult.ok(orderService.listShopOrders(user.getUserId(), page, limit, status));
    }

    @GetMapping("/{orderId}")
    @Login
    @ShopAccess
    @ApiOperation("店员订单详情")
    public SoulmateResult<ShopOrderVO> getShopOrderDetail(
            @LoginUser UserEntity user,
            @PathVariable("orderId") String orderId) {
        return SoulmateResult.ok(orderService.getShopOrderDetail(user.getUserId(), orderId));
    }

    @PostMapping("/{orderId}/accept")
    @Login
    @ShopAccess
    @ApiOperation("店员接单")
    public SoulmateResult<ShopOrderVO> acceptOrder(
            @LoginUser UserEntity user,
            @PathVariable("orderId") String orderId) {
        return SoulmateResult.ok(orderService.acceptShopOrder(user.getUserId(), orderId));
    }

    @PostMapping("/{orderId}/reject")
    @Login
    @ShopAccess
    @ApiOperation("店员拒单")
    public SoulmateResult<ShopOrderVO> rejectOrder(
            @LoginUser UserEntity user,
            @PathVariable("orderId") String orderId) {
        return SoulmateResult.ok(orderService.rejectShopOrder(user.getUserId(), orderId));
    }

    @PostMapping("/{orderId}/complete")
    @Login
    @ShopAccess
    @ApiOperation("店员确认完成订单（仅 in_progress）")
    public SoulmateResult<ShopOrderVO> completeOrder(
            @LoginUser UserEntity user,
            @PathVariable("orderId") String orderId) {
        return SoulmateResult.ok(orderService.completeShopOrder(user.getUserId(), orderId));
    }

    @PostMapping("/{orderId}/refund")
    @Login
    @ShopAccess
    @ApiOperation("店员退款（已支付订单）")
    public SoulmateResult<ShopOrderVO> refundOrder(
            @LoginUser UserEntity user,
            @PathVariable("orderId") String orderId) {
        return SoulmateResult.ok(orderService.refundShopOrder(user.getUserId(), orderId));
    }
}
