package com.bsc.autotrade.utility;

public class DataConvert {
    public static String convertExchange(String exchange) {
		String returnVal = null;
		switch (exchange) {
		case "HSX":
		case "HOSE":
			returnVal = "HSX";
			break;
		case "HNX":
		case "UPCOM":
			returnVal = "HNX";
			break;
		default:
			returnVal = exchange;
		}
		return returnVal;
	}

    public static String convertBoard(String board) {
		String returnVal = null;
		switch (board) {
		case "HSX":
		case "HOSE":
			returnVal = "HSX";
			break;
		case "HNX":
		case "UPCOM":
		default:
			returnVal = board;
		}
		return returnVal;
	}


//	public static String getCacheFromClassCD(String classcd) {
//		if (classcd.equalsIgnoreCase(CommonConstants.ClassCD.UOM)) {
//			return CommonConstants.KEY_CACHE.UOM_CACHE;
//		}
//
//		return null;
//	}
}
