package com.bsc.autotrade.api.model;

import com.bsc.autotrade.constant.CommonConstants;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class WrapperEnity {

    private RequestWrapper request;
    private ResponseWrapper response;

    public boolean isError() {
        if (response != null && !CommonConstants.ErrorCodes.SUCCESS.equalsIgnoreCase(response.getEc())) {
            return true;
        } else {
            return false;
        }
    }

}
