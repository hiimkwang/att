package com.bsc.autotrade.api.model.response;

import com.bsc.autotrade.model.TradeOrder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class GetOrderHistResponseDetail extends AbstractResponseDetail {
    private List<TradeOrder> orderDataList;
    private int page;
    private int size;
    private long total;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrev;
}
