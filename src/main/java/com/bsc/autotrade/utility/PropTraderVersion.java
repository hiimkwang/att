package com.bsc.autotrade.utility;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

public final class PropTraderVersion {

	private static final String MINOR_VERSION_FORMAT = "HH:mm-dd/MM/yyyy";
	private static final String MAJOR = "BSC"; //Company
	private static final String MINOR = "14:10-08/01/2026"; //Format: yyMMddHHmm

	public static String getVersion() {
		return MAJOR + "." + MINOR;
	}
	
	public static void main(String[] agrs) {
		DateFormat df = new SimpleDateFormat(MINOR_VERSION_FORMAT);
		System.out.println("MINOR: ");
		System.out.print(df.format(new Date()));
	}

}
