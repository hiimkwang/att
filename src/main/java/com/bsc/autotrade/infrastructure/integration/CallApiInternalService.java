package com.bsc.autotrade.infrastructure.integration;

import com.bsc.autotrade.constant.CommonConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@Service
public class CallApiInternalService {
    @Value("${service.api-internal.url}")
    private String url;

    public String process(String function, String method, String message, Map<String, String> queryParams) {
        HttpURLConnection connection = null;
        String response = null;

        try {
            final String baseUrl = url + function;
            final String endpointURL = appendQuery(baseUrl, queryParams);

            final boolean hasBody = message != null && !message.trim().isEmpty();
            final String httpMethod = (method == null || method.isBlank()) ? "GET" : method.trim().toUpperCase();

            URL toEndpoint = new URL(endpointURL);
            connection = (HttpURLConnection) toEndpoint.openConnection();
            connection.setRequestMethod(httpMethod);
            connection.setUseCaches(false);
            connection.setConnectTimeout(CommonConstants.Timeout.DEFAULT_HTTP_CONNECTION_TIMEOUT);
            connection.setReadTimeout(CommonConstants.Timeout.DEFAULT_HTTP_READ_TIMEOUT);
            connection.setRequestProperty("Accept", "application/json");

            if (hasBody) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                byte[] payload = message.getBytes(StandardCharsets.UTF_8);
                connection.setFixedLengthStreamingMode(payload.length);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(payload);
                    out.flush();
                }
            } else if ("POST".equals(httpMethod) || "PUT".equals(httpMethod)) {
                connection.setDoOutput(true);
                connection.setFixedLengthStreamingMode(0);
            }

            int code = connection.getResponseCode();
            boolean ok = code >= 200 && code < 400;

            InputStream is = null;
            try {
                is = connection.getInputStream();
            } catch (Exception ex) {
                is = connection.getErrorStream();
            }
            response = readAll(is);

            if (!ok) {
                log.error("Call API failed. code={} | endpoint={} | mode={} | resp={}",
                        code, endpointURL, hasBody ? "POST_WITH_BODY" : "POST_QUERY_NO_BODY", response);
            } else {
                log.debug("API OK. code={} | endpoint={} | mode={} | reqBody={}",
                        code, endpointURL, hasBody ? "POST_WITH_BODY" : "POST_QUERY_NO_BODY",
                        hasBody ? message : "<none>");
            }
            return response;

        } catch (Exception e) {
            log.error("ERROR ===> ", e);
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static String readAll(InputStream is) throws IOException {
        if (is == null) return "";
        try (BufferedReader rd = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = rd.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }

    private static String appendQuery(String baseUrl, Map<String, String> params) throws UnsupportedEncodingException {
        if (params == null || params.isEmpty()) return baseUrl;

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (e.getKey() == null || e.getKey().isEmpty()) continue;
            String key = urlEncode(e.getKey());
            String val = e.getValue() == null ? "" : urlEncode(e.getValue());
            if (sb.length() > 0) sb.append('&');
            sb.append(key).append('=').append(val);
        }
        String query = sb.toString();

        if (baseUrl.contains("?")) {
            if (baseUrl.endsWith("?") || baseUrl.endsWith("&")) return baseUrl + query;
            return baseUrl + "&" + query;
        } else {
            return baseUrl + "?" + query;
        }
    }


    private static String urlEncode(String s) throws UnsupportedEncodingException {
        return URLEncoder.encode(s, StandardCharsets.UTF_8.name()).replace("+", "%20");
    }


}
