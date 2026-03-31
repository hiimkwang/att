package com.bsc.autotrade.modules.sip.controller;

import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.service.GatewayService;
import com.bsc.autotrade.constant.CommonConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/autotrade")
@Slf4j
public class SipControlller {

    @Autowired
    GatewayService gatewayService;

    @PostMapping(CommonConstants.Paths.SIP)
    public ResponseEntity<ResponseWrapper> placeOrder(@RequestBody String request) {
        try {
            ResponseWrapper response = gatewayService.process(request);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }


}
