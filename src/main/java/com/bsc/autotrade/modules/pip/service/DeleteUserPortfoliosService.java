package com.bsc.autotrade.modules.pip.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.pip.DeleteUserPortfoliosRequestDetail;
import com.bsc.autotrade.api.model.response.pip.DeleteUserPortfoliosResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.modules.pip.repository.PipPlanRepository; // Repo quản lý Lệnh định kỳ
import com.bsc.autotrade.modules.pip.repository.UserPortfolioRepository; // Repo quản lý Danh mục
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DeleteUserPortfoliosService {

    @Autowired
    private UserPortfolioRepository userPortfolioRepository;

    @Autowired
    private PipPlanRepository pipPlanRepository;

    @Autowired
    private EnityFactory enityFactory;

    public ResponseWrapper process(RequestWrapper request) {
        log.info("Process DeleteUserPortfoliosService: " + request.toString());
        ResponseWrapper response = null;
        try {
            DeleteUserPortfoliosRequestDetail detail = (DeleteUserPortfoliosRequestDetail) request.getDetail();
            String portfolioId = detail.getPortfolioId();
            String acctNo = detail.getAcctNo();

            boolean isBeingUsed = pipPlanRepository.isPortfolioInUse(portfolioId, acctNo);

            if (isBeingUsed) {
                return enityFactory.errorResponseEnity(
                        CommonConstants.ErrorCodes.BAD_REQUEST,
                        "Danh mục đang được sử dụng trong kế hoạch đầu tư. Vui lòng tạm dừng kế hoạch trước khi xóa.",
                        ""
                );
            }

            boolean isDeleted = userPortfolioRepository.deletePortfolio(portfolioId, acctNo);

            if (isDeleted) {

                response = enityFactory.successedResponseEnity(request.getMsgType());
                DeleteUserPortfoliosResponseDetail resDetail = (DeleteUserPortfoliosResponseDetail) response.getDetail();
                resDetail.setPortfolioId(resDetail.getPortfolioId());
                resDetail.setStatus("DELETED");
                return enityFactory.successedResponseEnity(request.getMsgType());
            } else {
                return enityFactory.errorResponseEnity(
                        CommonConstants.ErrorCodes.INVALID_PARAM,
                        "Danh mục không tồn tại hoặc không thuộc về tài khoản này.",
                        ""
                );
            }

        } catch (Exception e) {
            log.error("Error deleting user portfolio", e);
            return enityFactory.errorResponseEnity(CommonConstants.ErrorCodes.INTERNAL_ERROR, "System Error", "");
        }
    }
}