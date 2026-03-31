package com.bsc.autotrade.modules.pip.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.pip.GetUserPortfoliosRequestDetail;
import com.bsc.autotrade.api.model.response.pip.GetPortfoliosResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.model.portfolio.PortfolioDTO;
import com.bsc.autotrade.modules.pip.repository.UserPortfolioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class GetUserPortfolioService {
    @Autowired
    private UserPortfolioRepository userPortfolioRepository;

    @Autowired
    EnityFactory enityFactory;


    @Autowired
    private DefaultPortfolioService defaultPortfolioService;

    public ResponseWrapper process(RequestWrapper request) {
        //log.info("process GetUserPortfolioService: " + request.toString());
        ResponseWrapper response;
        GetUserPortfoliosRequestDetail detail = (GetUserPortfoliosRequestDetail) request.getDetail();

        try {
            List<PortfolioDTO> finalPortfolios = new ArrayList<>();
            try {
                List<PortfolioDTO> defaultPortfolios = defaultPortfolioService.getDefaultPortfolios();
                if (defaultPortfolios != null) {
                    finalPortfolios.addAll(defaultPortfolios);
                }
            } catch (Exception e) {
                log.error("Failed to load default portfolios", e);
            }

            try {
                List<PortfolioDTO> userPortfolios = userPortfolioRepository.getPortfoliosByAccount(detail.getCustodyCd(), detail.getAcctNo());
                if (userPortfolios != null) {
                    finalPortfolios.addAll(userPortfolios);
                }
            } catch (Exception e) {
                log.error("Failed to load user portfolios", e);
            }

            response = enityFactory.successedResponseEnity(request.getMsgType());
            GetPortfoliosResponseDetail responseDetail = (GetPortfoliosResponseDetail) response.getDetail();

            responseDetail.setPortfolios(finalPortfolios);

        } catch (Exception e) {
            log.error("Error getting portfolios: ", e);
            response = enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INTERNAL_ERROR, "Lỗi hệ thống khi lấy danh mục", "");
        }

        return response;
    }
}
