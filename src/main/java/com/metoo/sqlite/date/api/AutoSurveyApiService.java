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
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.net.URI;
import java.net.URISyntaxException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.metoo.sqlite.utils.encryption.AesEncryptUtils.sha1;

/**
 * 自动测绘检测api服务
 */
@Slf4j
@Service
public class AutoSurveyApiService extends BaseCall {
    @Resource
    private ISysconfigService sysconfigService;
    /**
     * 构造函数
     *
     * @param restTemplate
     */
    public AutoSurveyApiService(RestTemplate restTemplate) {
        super(restTemplate);
    }
    /**
     * 组装检测参数
     * @param unitId
     * @return
     */
    public BusiParamDto checkParam(Long unitId){
        BusiParamDto paramDto = new BusiParamDto();
        paramDto.setHttpMethod("GET");
        Map<String, Object> param = MapUtil.newHashMap(8);
        param.put("unitId", unitId);
        paramDto.setParamMap(param);
        return paramDto;
    }
    @Override
    public Map<String, Object> addDefaultParam(Map<String, Object> maps) {
        return maps;
    }

    @Override
    public String executeCall(String url, HttpMethod method, HttpEntity requestEntity, Map<String, Object> maps) throws URISyntaxException {
        if (null == maps) {
            maps = new HashMap<>(8);
        }
        ParameterizedTypeReference<String> reference = new ParameterizedTypeReference<String>() {
        };
        log.info("===== 远程接口请求开始 =====");
        log.info("请求URL: {}", url);
        log.info("请求方法: {}", method);
        if (requestEntity != null) {
            log.info("请求头: {}", requestEntity.getHeaders());
            log.info("请求体: {}", requestEntity.getBody());
        }
        log.info("请求参数: {}", maps);
        URI uri = new URI(url);
        ResponseEntity<String> exchange = restTemplate.exchange(uri, method, requestEntity, reference);
        // ===================== 打印响应信息 =====================
        log.info("响应状态码: {}", exchange.getStatusCode());
        if (exchange.getBody() != null) {
            log.info("响应原始结果: {}", exchange.getBody());
        }
        if (exchange.getStatusCode().is2xxSuccessful()) {
            String result = exchange.getBody();
            if (StrUtil.isNotEmpty(result)) {
                JSONObject json = JSONObject.parseObject(result, JSONObject.class);
                return json.getString("data");
            }
            log.info("调用远程测绘接口返回参数：{}", result);
        } else {
            log.error("调用远程测绘接口口错误：{}",exchange.getStatusCode());
        }
        return "";
    }

    @Override
    public HttpHeaders getHeaders() {
        HttpHeaders requestHeaders = new HttpHeaders();
        String nonce = UUID.randomUUID().toString();
        requestHeaders.set("nonce", nonce);
        String timestamp = DateTools.getTimestamp();
        requestHeaders.set("timestamp", timestamp);
        try {
            String signature = sha1(timestamp +nonce);
            requestHeaders.set("signature", signature);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        requestHeaders.setContentType(MediaType.APPLICATION_JSON);
        // 设置字符集编码为 UTF-8(必须)
        requestHeaders.set("charset", "UTF-8");
        return requestHeaders;
    }

    @Override
    public String getUrl() {
        Sysconfig checkSurveyUrl = sysconfigService.getByKey("api.netmap.check.url");
        if(checkSurveyUrl.getUrl() == null || "".equals(checkSurveyUrl.getUrl())){
            throw new RuntimeException("远程测绘接口url为空");
        }
        return checkSurveyUrl.getUrl();
    }

    @Override
    public Map<String, Object> buildBody(HttpMethod httpMethod, Map<String, Object> requestBody, Map<String, Object> maps) {
        if (HttpMethod.POST == httpMethod) {
            Map<String, Object> requestBodyNew = new HashMap<>(8);
            //添加属性条件
            maps.forEach((k, v) -> {
                requestBodyNew.put(k, v);
            });
            return requestBodyNew;
        }
        return requestBody!=null ?requestBody:new HashMap<>(8);
    }
}
