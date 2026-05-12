package com.metoo.sqlite.date.api;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.metoo.sqlite.entity.Sysconfig;
import com.metoo.sqlite.manager.api.remote.BaseCall;
import com.metoo.sqlite.manager.api.remote.BusiParamDto;
import com.metoo.sqlite.service.ISysconfigService;
import com.metoo.sqlite.utils.date.DateTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.metoo.sqlite.utils.encryption.AesEncryptUtils.sha1;

/**
 * 自动测绘推送结果api服务
 */
@Slf4j
@Service
public class AutoSurveyUploadApiService  {

    @Resource
    private RestTemplate restTemplate;
    @Resource
    private ISysconfigService sysconfigService;
    /**
     * 文件上传（单独实现，不依赖BaseCall的call方法）
     * @param file 要上传的文件
     * @return 上传结果
     */
    public String uploadFile(File file) {
        try {
            String url = getUrl();
            HttpHeaders headers = getUploadHeaders();
            // 构建multipart body
            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            // 添加文件
            FileSystemResource fileResource = new FileSystemResource(file);
            body.add("file", fileResource);
            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            log.info("===== 文件上传请求开始 =====");
            log.info("请求URL: {}", url);
            log.info("文件: {}", file.getAbsolutePath());
            log.info("文件大小: {} bytes", file.length());
            if (requestEntity != null) {
                log.info("请求头: {}", requestEntity.getHeaders());
                log.info("请求体: {}", requestEntity.getBody());
            }
            URI uri = new URI(url);
            ParameterizedTypeReference<String> reference = new ParameterizedTypeReference<String>() {};
            ResponseEntity<String> exchange = restTemplate.exchange(uri, HttpMethod.POST, requestEntity, reference);
            log.info("响应状态码: {}", exchange.getStatusCode());
            if (exchange.getBody() != null) {
                log.info("响应原始结果: {}", exchange.getBody());
            }

            if (exchange.getStatusCode().is2xxSuccessful()) {
                String result = exchange.getBody();
                return result;
            } else {
                log.error("测绘文件上传失败，状态码：{}", exchange.getStatusCode());
                return "";
            }
        } catch (Exception e) {
            log.error("测绘文件上传异常", e);
            return "";
        }
    }
    /**
     * 获取文件上传专用的请求头
     */
    private HttpHeaders getUploadHeaders() {
        HttpHeaders requestHeaders = new HttpHeaders();
        String nonce = UUID.randomUUID().toString();
        requestHeaders.set("nonce", nonce);
        String timestamp = DateTools.getTimestamp();
        requestHeaders.set("timestamp", timestamp);
        try {
            String signature = sha1(timestamp + nonce);
            requestHeaders.set("signature", signature);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        // 文件上传必须使用 multipart/form-data
        requestHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        requestHeaders.set("charset", "UTF-8");
        return requestHeaders;
    }

    public String getUrl() {
        Sysconfig checkSurveyUrl = sysconfigService.getByKey("api.netmap.upload.url");
        if(checkSurveyUrl.getUrl() == null || "".equals(checkSurveyUrl.getUrl())){
            throw new RuntimeException("远程测绘接口url为空");
        }
        return checkSurveyUrl.getUrl();
    }
}
