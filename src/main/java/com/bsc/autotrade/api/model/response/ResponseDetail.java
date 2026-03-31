package com.bsc.autotrade.api.model.response;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Setter
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@ToString(includeFieldNames = true)
@Builder
public class ResponseDetail {
    private String requestId;
    private String quoteId;
    //private String dbErrorMessage;
}
