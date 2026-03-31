package com.bsc.autotrade.api.factory;


import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.WrapperEnity;
import com.bsc.autotrade.api.model.response.IResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;

import static com.bsc.autotrade.constant.CommonConstants.OrderErrorMsg.SUCCESS;

@Component
@Slf4j
public class EnityFactory {

    private final static ObjectMapper mapper = new ObjectMapper();

    public WrapperEnity receiveRequest(String json) {
        RequestWrapper request;
        WrapperEnity enity = new WrapperEnity();
        try {
            request = mapper.readValue(json, RequestWrapper.class);
            //log.info("receiveRequest: parse: " + request.toString());
            enity.setRequest(request);

        } catch (IOException e) {
            log.error("", e);
            errorResponseEnity(CommonConstants.ErrorCodes.BAD_REQUEST, e);
            return enity;
        }

        return enity;
    }


    public ResponseWrapper errorResponseEnity(String ec, Exception e) {
        return errorResponseEnity(ec, e != null ? e.getMessage() : null, "");
    }

    public ResponseWrapper errorResponseEnity(String ec, String em, String dbErrorCode) {
        ResponseWrapper response = ResponseWrapper.builder().ec(ec).em(em).build();
        return response;
    }

    public ResponseWrapper successedResponseEnity() {
        ResponseWrapper response = ResponseWrapper.builder().ec(CommonConstants.ErrorCodes.SUCCESS).em(SUCCESS).build();
        return response;
    }

    public ResponseWrapper successedResponseEnity(String type) {
        ResponseWrapper response = successedResponseEnity();
        IResponseDetail detail = null;
        ObjectNode node = mapper.createObjectNode();
        node.put(CommonConstants.Fields.TYPE, type);
        try {
            detail = mapper.readValue(node.traverse(), IResponseDetail.class);
        } catch (IOException e) {
            log.error("", e);
        }
        response.setDetail(detail);
        return response;

    }

}