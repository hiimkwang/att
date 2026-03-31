package com.bsc.autotrade.api.model.response.pip;

import com.bsc.autotrade.api.model.response.AbstractResponseDetail;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserPortfolioResponseDetail extends AbstractResponseDetail {
    private String portfolioId;     // ID danh mục vừa tạo
    private String portfolioName;     // Tên danh mục vừa tạo
    private String status;          // SUCCESS
}