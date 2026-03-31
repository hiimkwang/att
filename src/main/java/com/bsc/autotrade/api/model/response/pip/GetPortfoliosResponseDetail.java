package com.bsc.autotrade.api.model.response.pip;

import com.bsc.autotrade.api.model.response.AbstractResponseDetail;
import com.bsc.autotrade.model.portfolio.PortfolioDTO;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class GetPortfoliosResponseDetail extends AbstractResponseDetail {
    private List<PortfolioDTO> portfolios;

}