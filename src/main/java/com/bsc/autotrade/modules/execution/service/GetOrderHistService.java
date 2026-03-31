package com.bsc.autotrade.modules.execution.service;

import com.bsc.autotrade.api.factory.EnityFactory;
import com.bsc.autotrade.api.model.RequestWrapper;
import com.bsc.autotrade.api.model.ResponseWrapper;
import com.bsc.autotrade.api.model.request.GetOrderHistequestDetail;
import com.bsc.autotrade.api.model.response.GetOrderHistResponseDetail;
import com.bsc.autotrade.constant.CommonConstants;
import com.bsc.autotrade.model.PageResult;
import com.bsc.autotrade.model.TradeOrder;
import com.bsc.autotrade.modules.execution.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class GetOrderHistService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    EnityFactory enityFactory;

    public ResponseWrapper process(RequestWrapper request) {
        log.info("process GetOrderHistService: " + request.toString());

        GetOrderHistequestDetail detail = (GetOrderHistequestDetail) request.getDetail();
        String quoteId = detail.getQuoteId();
        String classCd = detail.getClassCd();

        int page = detail.getPage() > 0 ? detail.getPage() : 1;
        int sizeIn = detail.getSize() > 0 ? detail.getSize() : 20;
        int size = Math.min(sizeIn, 200); // Max limit

        try {
            PageResult<TradeOrder> pr = orderRepository.getTradeOrderHistory(quoteId, classCd, page, size);

            ResponseWrapper resp = enityFactory.successedResponseEnity(request.getMsgType());
            GetOrderHistResponseDetail body = (GetOrderHistResponseDetail) resp.getDetail();

            body.setOrderDataList(pr.getItems());
            body.setPage(pr.getPage());
            body.setSize(pr.getSize());
            body.setTotal(pr.getTotal());
            body.setTotalPages(pr.getTotalPages());
            body.setHasNext(pr.isHasNext());
            body.setHasPrev(page > 1);

            return resp;
        }catch (Exception e) {
            log.error("Error getData OrderHist, quoteId={}, err={}", quoteId, e.getMessage(), e);
            return enityFactory.errorResponseEnity(
                    CommonConstants.ErrorCodes.DB_ISSUE,
                    "Lỗi hệ thống khi lấy lịch sử lệnh",
                    e.getMessage()
            );
        }
    }
}