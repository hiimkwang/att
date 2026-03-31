package com.bsc.autotrade.utility;

import java.io.UnsupportedEncodingException;

import org.apache.commons.codec.binary.Base64;

import lombok.extern.slf4j.Slf4j;


@Slf4j
public class Base64Util {
	private final String CHARSET = "UTF-8";

	public byte[] compressBytes(String uncompressed) {
		try {
			return Base64.decodeBase64(uncompressed.getBytes(CHARSET));
		} catch (UnsupportedEncodingException e) {
			log.error("compressBytes.:" + uncompressed, e);
		}
		return null;
	}

	public String uncompressBytes(byte[] strBytes) {
		try {
			return new String(Base64.encodeBase64(strBytes), CHARSET);
		} catch (UnsupportedEncodingException e) {
			log.error("uncompressBytes.:" + new String(strBytes), e);
			return null;
		}
	}
}
