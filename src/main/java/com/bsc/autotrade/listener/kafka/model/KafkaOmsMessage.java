package com.bsc.autotrade.listener.kafka.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@Setter
@Getter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class KafkaOmsMessage {
	private static final long serialVersionUID = 1L;
	private String source;

	@JsonProperty("TXDATE")
	private String txdate;

	@JsonProperty("QUOTEID")
	private String quoteId;

	@JsonProperty("SYMBOL")
	private String symbol;

	@JsonProperty("SIGNALTYPE")
	private SignalType signalType;

	@JsonProperty("REFQUOTEID")
	private String refQuoteId;

	@JsonProperty("ACCTNO")
	private String acctno;

	@JsonProperty("EXCHANGE")
	private String exchange;

	@JsonProperty("QUOTE_QTTY")
	private Long quoteQtty;

	@JsonProperty("EXEC_QTTY")
	private Long execQtty;

	@JsonProperty("CANCEL_QTTY")
	private Long cancelQtty;

	@JsonProperty("REMAIN_QTTY")
	private Long remainQtty;

	@JsonProperty("EXEC_PRICE")
	private BigDecimal execPrice;

	@JsonProperty("SESSIONEX")
	private String sessionex;

	@JsonProperty("LQTTY")
	private Long lQtty;

	@JsonProperty("SQTTY")
	private Long sQtty;

	@JsonProperty("VIA")
	private String via;

	@JsonProperty("REQUESTID")
	private String requestId;

	@JsonProperty("ORDERID")
	private String orderId;

	private String realtime;

	@JsonProperty("SIDE")
	private String side;

	@JsonProperty("USERID")
	private String userId;

	@JsonProperty("MARKETID")
	private String marrketID;

	private String type;

}
