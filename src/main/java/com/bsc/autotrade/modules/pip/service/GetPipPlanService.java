package com.bsc.autotrade.modules.pip.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.pip.GetPipPlansRequestDetail;
import com.bsc.autotrade.api.model.response.pip.GetPipPlansResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.model.Quote;
import com.bsc.autotrade.model.portfolio.PortfolioDTO;
import com.bsc.autotrade.modules.pip.repository.PipPlanRepository;
import com.bsc.autotrade.modules.pip.repository.UserPortfolioRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class GetPipPlanService {
    @Autowired
    private PipPlanRepository pipPlanRepository;

    @Autowired
    private UserPortfolioRepository userPortfolioRepository;

    @Autowired
    private DefaultPortfolioService defaultPortfolioService;

    @Autowired
    EnityFactory enityFactory;

    public ResponseWrapper process(RequestWrapper request) {
        log.info("process GetPipPlanService: " + request.toString());
        ResponseWrapper response;
        GetPipPlansRequestDetail detail = (GetPipPlansRequestDetail) request.getDetail();

        // 1. Lấy danh sách Quote từ DB
        // Do đã gộp các trường restructureCycle... vào Quote, Repository sẽ tự map dữ liệu này lên
        List<Quote> quotes = pipPlanRepository.findByAcctNos(detail.getAcctNos());

        if (quotes != null) {
            // 2. Chỉ cần enrich tên Portfolio (vì trong Quote thường chỉ lưu ID)
            enrichPortfolioNames(quotes);

            response = enityFactory.successedResponseEnity(request.getMsgType());
            GetPipPlansResponseDetail responseDetail = (GetPipPlansResponseDetail) response.getDetail();
            responseDetail.setQuotes(quotes);
        } else {
            return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.BAD_REQUEST, CommonConstants.ErrorMessages.BAD_REQUEST, "");
        }
        return response;
    }

    private void enrichPortfolioNames(List<Quote> quotes) {
        if (quotes == null || quotes.isEmpty()) return;

        // Lấy danh sách Portfolio mặc định để check trước (đỡ query DB nhiều lần nếu là portfolio hệ thống)
        List<PortfolioDTO> defaultPortfolios = defaultPortfolioService.getDefaultPortfolios();

        for (Quote quote : quotes) {
            String pId = quote.getPortfolioId();
            if (pId == null) {
                quote.setPortfolioName("");
                continue;
            }

            String pName = "Unknown Portfolio"; // Tên mặc định nếu không tìm thấy

            // A. Kiểm tra trong danh mục mặc định (BSC10...)
            Optional<PortfolioDTO> defP = defaultPortfolios.stream()
                    .filter(p -> p.getId().equals(pId))
                    .findFirst();

            if (defP.isPresent()) {
                pName = defP.get().getName();
            } else {
                // B. Kiểm tra danh mục tự tạo của User
                try {
                    // Ưu tiên dùng hàm get name trực tiếp nếu có
                    String nameFromDb = userPortfolioRepository.getPortfolioNameById(pId);

                    if (nameFromDb != null && !nameFromDb.isEmpty()) {
                        pName = nameFromDb;
                    } else {
                        // Fallback: Tìm trong list portfolio của user
                        List<PortfolioDTO> userPs = userPortfolioRepository.getPortfoliosByAccount(quote.getCustodyCd(), quote.getAcctNo());
                        if (userPs != null) {
                            pName = userPs.stream()
                                    .filter(p -> p.getId().equals(pId))
                                    .findFirst()
                                    .map(PortfolioDTO::getName)
                                    .orElse(pName);
                        }
                    }
                } catch (Exception e) {
                    log.warn("Failed to fetch portfolio name for ID: " + pId, e);
                }
            }

            quote.setPortfolioName(pName);
        }
    }
}