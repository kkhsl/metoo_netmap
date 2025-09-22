package com.metoo.sqlite.date.api;


import com.metoo.sqlite.manager.utils.jx.EncrypUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author HKK
 * @version 1.0
 * @date 2024-06-29 21:11
 */
@Slf4j
@Service
public class TrafficPushApiService {

    private final RestTemplate restTemplate;

    @Autowired
    public TrafficPushApiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // 超时
    public String callNetmapApi(String apiUrl, NetmapPushRequestParams netmapPushRequestParams) throws Exception {

        // 设置请求头
        HttpHeaders headers = new HttpHeaders();

        headers.set("nonce", netmapPushRequestParams.getNonce());
        headers.set("timestamp", netmapPushRequestParams.getTimestamp());
        try {
            String signature = sha1(netmapPushRequestParams.getTimestamp() + netmapPushRequestParams.getNonce());
            headers.set("signature", signature);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }

        headers.setContentType(MediaType.APPLICATION_JSON);

        // 设置字符集编码为 UTF-8(必须)
        headers.set("charset", "UTF-8");

        HttpEntity<String> requestBody = new HttpEntity<>(netmapPushRequestParams.getData(), headers);
        try {
            log.info("Api exchange =================================");
            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    requestBody,
                    String.class
            );
            log.info("Api body=================================" + response.getBody());

            return response.getBody();
        } /*catch (HttpHostConnectException e) {// 会被spring restTemplate异常封装类拦截
            log.error("无法连接到目标主机: {}", e.getMessage());
        }*/ catch (ResourceAccessException e) {
            log.error("网络连接问题: {}", e.getMessage());
        } catch (HttpServerErrorException | HttpClientErrorException e) {
            log.error("HTTP 错误响应: 状态码 - {}", e.getStatusCode());
            log.error("请求失败: {}", e.getMessage());
        } catch (RestClientException e) {
            log.error("请求失败: {}", e.getMessage());
        } catch (Exception e) {
            log.info("其他异常： {}", e.getMessage());
        }
        return "";
    }

    public static String sha1(String input) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(input.getBytes());
        String str = encodeHex(digest);
//        return Hex.toHexString(digest);
        return str;

//        StringBuilder sb = new StringBuilder();
//        for (byte b : digest) {
//            sb.append(String.format("%02x", b));
//        }
//        return sb.toString();
    }

    private static final char[] HEX_CODE = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    public static String encodeHex(byte[] bytes) {
        StringBuilder r = new StringBuilder(bytes.length * 2);
        byte[] var2 = bytes;
        int var3 = bytes.length;

        for (int var4 = 0; var4 < var3; ++var4) {
            byte b = var2[var4];
            r.append(HEX_CODE[b >> 4 & 15]);
            r.append(HEX_CODE[b & 15]);
        }

        return r.toString();
    }

}
