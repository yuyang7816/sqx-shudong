package com.sqx.modules.dataCenter.controller;

import com.sqx.common.utils.Result;
import com.sqx.modules.dataCenter.service.DataCenterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dataCenter")
@Api(value = "数据中心", tags = {"数据中心"})
public class DataCenterController {

    @Autowired
    private DataCenterService dataCenterService;

    @GetMapping("/dashboard")
    @ApiOperation("数据中心看板统计")
    public Result dashboard(@RequestParam(defaultValue = "7") String rangeType,
                            @RequestParam(required = false) String startDate,
                            @RequestParam(required = false) String endDate) {
        return dataCenterService.getDashboard(rangeType, startDate, endDate);
    }
}
