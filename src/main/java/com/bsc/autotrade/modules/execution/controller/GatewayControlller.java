package com.bsc.autotrade.modules.execution.controller;

import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.service.GatewayService;
import com.bsc.autotrade.constant.CommonConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/autotrade")
@Slf4j
public class GatewayControlller {

    @Autowired
    GatewayService gatewayService;

    @PostMapping(CommonConstants.Paths.ORDERS)
    public ResponseEntity<ResponseWrapper> placeOrder(@RequestBody String request) {
        try {
            ResponseWrapper response = gatewayService.process(request);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}
