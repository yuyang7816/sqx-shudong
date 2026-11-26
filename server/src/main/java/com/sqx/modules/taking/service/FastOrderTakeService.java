package com.sqx.modules.taking.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.common.utils.Result;
import com.sqx.modules.taking.entity.FastOrder;
import com.sqx.modules.taking.entity.FastOrderTake;
import com.sqx.modules.taking.entity.OrderTaking;

import java.util.List;

public interface FastOrderTakeService extends IService<FastOrderTake> {

    Result insertFastOrderTake(FastOrderTake fastOrderTake);

    Result cancelFastOrderTake(Long fastOrderTakeId);

    Result selectFastOrderTakeList(Long fastOrderId);

    Result selectFastOrderTakeLists(Long fastOrderId);

    Result selectFastOrderTakePage(Integer page,Integer limit,FastOrder fastOrder);

}

