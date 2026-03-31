package com.bsc.autotrade.api.model;

import com.bsc.autotrade.constant.CommonConstants;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ValidationResult {
    private String ec;
    private String em;

    public ValidationResult() {
        this.ec = CommonConstants.ErrorCodes.SUCCESS;
    }

    public boolean isError() {
        return !ec.equals(CommonConstants.ErrorCodes.SUCCESS);
    }


}
