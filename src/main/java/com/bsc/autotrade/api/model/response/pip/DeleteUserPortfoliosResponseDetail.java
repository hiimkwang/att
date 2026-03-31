package com.bsc.autotrade.api.model.response.pip;

import com.bsc.autotrade.api.model.response.AbstractResponseDetail;
import com.bsc.autotrade.model.portfolio.PortfolioDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DeleteUserPortfoliosResponseDetail extends AbstractResponseDetail {
    private String portfolioId;     // ID danh mục vừa tạo
    private String portfolioName;     // Tên danh mục vừa tạo
    private String status;          // SUCCESS
}