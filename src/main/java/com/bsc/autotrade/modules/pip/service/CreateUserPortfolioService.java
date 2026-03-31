package com.bsc.autotrade.modules.pip.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.pip.CreateUserPortfolioRequestDetail;
import com.bsc.autotrade.api.model.response.pip.CreateUserPortfolioResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.data.CommonRepository;
import com.bsc.autotrade.model.portfolio.PortfolioItemDTO;
import com.bsc.autotrade.modules.pip.repository.UserPortfolioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@Slf4j
public class CreateUserPortfolioService {
    @Autowired
    private UserPortfolioRepository userPortfolioRepository;

    @Autowired
    private CommonRepository commonRepository;

    @Autowired
    EnityFactory enityFactory;

    @Value("${app.pip.default.allowed-portfolios:}")
    private String allowedPortfoliosConfig;


    public ResponseWrapper process(RequestWrapper request) {
        log.info("process CreateUserPortfolioService: " + request.toString());
        ResponseWrapper response;
        CreateUserPortfolioRequestDetail detail = (CreateUserPortfolioRequestDetail) request.getDetail();

        try {
            if (detail.getSymbols() == null || detail.getSymbols().isEmpty()) {
                return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.BAD_REQUEST, "Danh sách mã không được để trống", "");
            }
            if (detail.getPortfolioName() == null || detail.getPortfolioName().isBlank()) {
                return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.BAD_REQUEST, "Tên danh mục không được để trống", "");
            }

            boolean isExist = userPortfolioRepository.isPortfolioNameExist(detail.getCustodyCd(), detail.getAcctNo(), detail.getPortfolioName().trim());
            List<String> allowedList = Arrays.asList(allowedPortfoliosConfig.split(","));
            if (allowedList.contains(detail.getPortfolioName().trim())) {
                isExist = true;
            }
            if (isExist) {
                log.warn("Portfolio name '{}' already exists for account {}", detail.getPortfolioName(), detail.getAcctNo());
                return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.BAD_REQUEST, "Tên danh mục đã tồn tại, vui lòng chọn tên khác", "");
            }

            String portfolioId = userPortfolioRepository.getSequence();
            if (portfolioId == null) portfolioId = String.valueOf(System.currentTimeMillis());

            List<PortfolioItemDTO> items = calculateEqualWeight(detail.getSymbols());

            userPortfolioRepository.createPortfolio(portfolioId, detail, items);

            response = enityFactory.successedResponseEnity(request.getMsgType());
            CreateUserPortfolioResponseDetail responseDetail = (CreateUserPortfolioResponseDetail) response.getDetail();
            responseDetail.setPortfolioId(portfolioId);
            responseDetail.setPortfolioName(detail.getPortfolioName());
            responseDetail.setStatus("SUCCESS");

        } catch (Exception e) {
            log.error("Error service create portfolio: ", e);
            response = enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INTERNAL_ERROR, "Lỗi hệ thống", "");
        }
        return response;
    }

    private List<PortfolioItemDTO> calculateEqualWeight(List<String> symbols) {
        List<PortfolioItemDTO> items = new ArrayList<>();
        int size = symbols.size();
        if (size == 0) return items;

        BigDecimal weight = BigDecimal.ONE.divide(new BigDecimal(size), 4, RoundingMode.DOWN);
        BigDecimal currentTotal = BigDecimal.ZERO;

        for (int i = 0; i < size; i++) {
            PortfolioItemDTO item = new PortfolioItemDTO();
            item.setSymbol(symbols.get(i));

            if (i == size - 1) {
                item.setWeight(BigDecimal.ONE.subtract(currentTotal));
            } else {
                item.setWeight(weight);
                currentTotal = currentTotal.add(weight);
            }
            items.add(item);
        }
        return items;
    }
}
