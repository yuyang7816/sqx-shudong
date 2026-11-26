package com.sqx.modules.dataCenter.service;

import com.sqx.common.utils.Result;

public interface DataCenterService {

    Result getDashboard(String rangeType, String startDate, String endDate);
}
