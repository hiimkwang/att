package com.bsc.autotrade.constant;

import java.time.format.DateTimeFormatter;


public class CommonConstants {

    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    //public static final SimpleDateFormat DATE_TIME_FORMAT = new SimpleDateFormat("yyyy-mm-dd hh:mm:ss");

    // EXCHANGE
    public static final String BOND_HNX_EXCHANGE_CODE = "BOND";
    public static final String EXCHANGE_HSX = "HSX";
    public static final String EXCHANGE_STO = "STO";
    public static final String EXCHANGE_HNX = "HNX";
    public static final String EXCHANGE_STX = "STX";
    public static final String EXCHANGE_UPCOM = "UPCOM";
    public static final String EXCHANGE_UPX = "UPX";
    public static final String EXCHANGE_HOSE = "HOSE";

    // MESSAGE TYPE
    public static final String MESSAGE_TYPE_R = "R";
    public static final String MESSAGE_TYPE_S = "S";

    // EVENT TYPE
    public static final String EVENT_TYPE_SESSION = "MK";
    public static final String EVENT_TYPE_CHANGE_WORKING_DATE = "SYS";
    public static final String CANCEL_ORDER_BY_SYMBOL = "EV";

    // SESSION
    public static final String OPEN_EX_CODE = "OPN";
    public static final String CONTINUE_EX_CODE = "CNT"; //
    public static final String CLOSE_EX_CODE = "CLS"; // ATC
    public static final String LUNCH_BREAK_EX_CODE = "LB";
    public static final String LAST_5_MINUTE_EX_CODE = "L5M";
    public static final String BEFOR_OPEN_EX_CODE = "BOPN";
    public static final String BEFOR_CNT_EX_CODE = "BCNT";
    public static final String END_MARKET_EX_CODE = "END";
    public static final String CROSS_MARKET_EX_CODE = "CROSS";

    // HSX
    public static final String HOSE_OPEN_EX_CODE = "P";
    public static final String[] HOSE_CONTINUE_EX_CODE = {"O", "E"};
    public static final String HOSE_CLOSE_EX_CODE = "A";
    public static final String HOSE_LUNCH_BREAK_EX_CODE = "I";
    public static final String HOSE_CROSS_EX_CODE = "C";
    public static final String[] HOSE_END_MARKET_EX_CODE = {"H", "J", "K", "G"};
    public static final String[] STO_CONTINUE_EX_CODE = {"O", "E"};
    // HNX
    // Phien lien tuc
    public static final String[] HNX_CONTINUE_EX_CODE = {"LIS_CON_NML", "LIS_CON_NEW", "LIS_CON_LTD", "LIS_CON_SPC"};
    public static final String[] UPCOM_CONTINUE_EX_CODE = {"UPC_CON_NML", "UPC_CON_NEW", "UPC_CON_LTD",
            "UPC_CON_SPC"};
    public static final String[] BOND_CONTINUE_EX_CODE = {"BON_CON_NML"};

    // 5 phut cuoi phien truoc huy sua
    public static final String[] HNX_L5M_EX_CODE = {"LIS_AUC_C_NML_LOC", "LIS_AUC_C_NEW_LOC", "LIS_AUC_C_LTD_LOC",
            "LIS_AUC_C_SPC_LOC"};
    public static final String[] UPCOM_L5M_EX_CODE = {"UPC_AUC_C_NML_LOC", "UPC_AUC_C_NEW_LOC", "UPC_AUC_C_LTD_LOC",
            "UPC_AUC_C_SPC_LOC"};

    // Phien ATC
    public static final String[] HNX_CLOSE_EX_CODE = {"LIS_AUC_C_NML", "LIS_AUC_C_NEW", "LIS_AUC_C_LTD",
            "LIS_AUC_C_SPC"};
    public static final String[] UPCOM_CLOSE_EX_CODE = {"UPC_AUC_C_NML", "UPC_AUC_C_NEW", "UPC_AUC_C_LTD",
            "UPC_AUC_C_SPC"};
    public static final String[] BOND_CLOSE_EX_CODE = {"BON_AUC_C_NML"};

    // PLO
    public static final String[] HNX_CROSS_EX_CODE_ARR = {"LIS_PTH_P_NML", "BON_PTH_P_NML", "LIS_PLO_NEW"};
    public static final String HNX_CROSS_EX_CODE = "LIS_PTH_P_NML"; // PLO
    public static final String UPCOM_CROSS_EX_CODE = "UPC_PTH_P_NML";
    public static final String BOND_CROSS_EX_CODE = "BON_PTH_P_NML";

    // ORDER status

    public class OrderStatus {
        public static final String ORDER_STATUS_PENDING = "P";
        public static final String WAIT_NEXT_DAY = "W";
        public static final String ORDER_STATUS_ACTIVED = "F";
        public static final String ORDER_STATUS_EXPIRE = "E";
        public static final String ORDER_STATUS_REJECT = "R";
        public static final String ORDER_STATUS_STOP = "N";
        public static final String ORDER_STATUS_CANCELED = "C";
        public static final String ORDER_IS_RETRY = "Y";
        public static final String WAITING_BUY = "B";
        public static final String NO_ACTIVE = "X";
        public static final String ORDER_STATUS_PROCESSING = "I";
    }


    public class InvestCycle {
        public static final String ONCE = "once";
        public static final String DAILY = "daily";
        public static final String WEEKLY = "weekly";
        public static final String MONTHLY = "monthly";
    }

    public final static class MarketFloorCode {
        public final static String HOSE = "10";
        public final static String HNX = "02";
        public final static String HNX_DERIVATIVE = "03";
        public final static String UPCOM = "04";
    }

    public final static class ExchangeTag207 {
        public final static String HOSE_XSTC = "XSTC";
        public final static String HNX_HSTC = "HSTC";
        public final static String HNX_DERIVATIVE_XHNF = "XHNF";
        public final static String UPCOM_XHNX = "XHNX";
    }
    public class OrderErrorCode {
        public static final String SUCCESS = "00";
        public static final String REJECT_BY_EXCHANGE = "01";
        public static final String INTERNAL_REJECT = "03";
    }

    public class OrderErrorMsg {
        public static final String SUCCESS = "SUCCESS";
        public static final String REJECT_BY_EXCHANGE = "Rejected by exchange";
    }

    //Notification Type
    public static final String NOTIFICATION_OMS = "OMS";
    public static final String NOTIFICATION_FLEX = "FLEX";

    //Order Sending Type
    public static final String ORDER_SENDING_OMS = "OMS";
    public static final String ORDER_SENDING_FLEX = "FLEX";
    public static final String ORDER_SENDING_DUAL = "DUAL";


    public static final String ORDER_SIDE_BUY = "B";
    public static final String ORDER_SIDE_SELL = "S";

    public class HnxOrdType {
        public static final String LIMIT_ORDER = "LO";
        public static final String MATCH_AND_KILL_ORDER = "MAK";
        public static final String MATCH_OR_KILL_ORDER = "MOK";
        public static final String MATCH_TRANSFER_LIMIT_ORDER = "MTL";
        public static final String AT_THE_CLOSE_ORDER = "ATC";
        public static final String MATCH_AT_THE_CLOSE_PRICE_ORDER = "PLO";
    }

    public class HoseOrdType {
        public static final String AT_THE_CLOSE_ORDER = "ATC";
        public static final String AT_THE_OPEN_ORDER = "ATO";
        public static final String LIMIT_ORDER = "LO";
        public static final String MARKET_PRICE_ORDER = "MP";
    }

    public static class OrderSender {
        public static final String TYPE_LIMIT = "LO";
        public static final String TYPE_MARKET = "market";
        public static final String VIA = "E";
        public static final String FUNCKEY = "fopks_openapi.pr_post_orders";
        public static final String SIDE = "buy";
    }

    public static class CancelOrder {
        public static final String FUNCKEY = "fopks_openapi.pr_delete_orders";
    }

    public final static class Paths {
        public final static String SIP = "/sip"; /*Systematic Investment Plan*/
        public final static String PIP = "/pip"; /*Portfolio Investment Plan*/
        public final static String ORDERS = "/orders";
        public final static String STATUS_ENGINE = "/status";
        public final static String CACHE = "/cache";
    }

    public final static class ErrorCodes {
        public final static String SUCCESS = "0";
        public final static String DB_ISSUE = "-999900";
        public final static String INVALID_SYMBOL = "-999901";
        public final static String INVALID_SESSION = "-999902";
        public final static String ODD_LOT_QTTY = "-999903";
        public final static String TOO_BIG_QTTY = "-999904";
        public final static String INVALID_LOT_QTTY = "-999905";
        public final static String OUT_OF_FLCE_BOUNDARY_PRICE = "-999906";
        public final static String WRONG_TICKSIZE_PRICE = "-999907";
        public final static String HALT_SYMBOL = "-999908";
        public final static String INVALID_ORDER = "-999910";
        public static final String INVALID_MSGTYPE = "-999911";
        public static final String AMEND_NOT_ALLOW = "-999912";
        public final static String BAD_REQUEST = "-999913";
        public static final String INTERNAL_ERROR = "-999914";
        public static final String INVALID_PARAM = "-999915";
        public static final String NOT_FOUND = "-999916";
        public static final String MARKET_CLOSED = "-999917";


    }

    public final static class ErrorMessages {
        public static final String INVALID_MSGTYPE = "MsgType is not supported";
        public static final String SUCCESS = "Success";
        public static final String DB_CANNOT_CREAT_QUOTE = "Cannot create quote";
        public static final String DB_ERROR_INSERT_STO = "Error inserting STO order";
        public static final String DB_ERROR_INSERT_TPSL = "Error inserting TPSL order";
        public static final String DB_ERROR_INSERT_SEO = "Error inserting SEO order";
        public static final String BAD_REQUEST = "BAD_REQUEST";
        public final static String INVALID_ORDER = "Cannot find Order with quoteid";
        public static final String CANCEL_ORDER_ERROR = "Error cancel order";
        public static final String INTERNAL_ERROR = "System Error";

    }

    public final static class CacheMap {
        public static final String STO_MAP = "STO_MAP";
        public static final String SEO_MAP = "SEO_MAP";

    }


    public final static class DetailTypes {

        public final static String SIP = "tx1001";
        public final static String GET_PLAN_SIP = "tx1002";
        public final static String CANCEL_SIP = "tx1003";

        public final static String GET_ORDER_HIST = "tx3001";
        public final static String RETRY_ORDER = "tx3002";

        public final static String PIP = "tx2001";
        public final static String GET_PLAN_PIP = "tx2002";
        public final static String CANCEL_PIP = "tx2003";

        public final static String CREATE_USER_PORFOLIO = "tx2004";
        public final static String GET_USER_PORFOLIO = "tx2005";
        public final static String DELETE_USER_PORFOLIO = "tx2006";

        public final static String RESTRUCTURE = "tx4001";
        public final static String GET_RESTRUCTURE_PLAN = "tx4002";
        public final static String GET_RESTRUCTURE_DETAIL = "tx4003";
        public final static String CANCEL_RESTRUCTURE_PLAN = "tx4004";
        public final static String GET_RESTRUCTURE_HISTORY= "tx4005";
    }

    public final static class CacheName {
        public final static String ORDERID = "ORDERID";
    }

    public final static class Action {
        public final static String PLACE_ORDER = "P";
        public final static String AMEND_ORDER = "A";
        public final static String STOP_ORDER = "S";
        public final static String CONTINUE_ORDER = "C";
        public final static String CANCEL_ORDER = "E";

    }

    public static final class Timeout {
        public static final int DEFAULT_HTTP_CONNECTION_TIMEOUT = 30000;
        public static final int DEFAULT_HTTP_READ_TIMEOUT = 30000;
    }

    public static final String MSGTYPE = "msgtype";
    public static final String OBJECT_TYPE = "objectype";

    public static final int DEFAULT_HTTP_CONNECTION_TIMEOUT = 30000;
    public static String via = "E";

    public final static class ClassCD {
        public final static String PIP = "PIP";
        public final static String SIP = "SIP";
        public final static String RESTRUCTURE = "RESTRUCTURE";

    }

    public final static class Fields {
        public static final String TYPE = "msgType";
    }
}