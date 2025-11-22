package com.metoo.sqlite.date.api;

import com.alibaba.fastjson.JSONObject;
import com.metoo.sqlite.entity.Sysconfig;
import com.metoo.sqlite.service.ISysconfigService;
import com.metoo.sqlite.utils.date.DateTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class NetmapDataPushApiUtils {

    @Autowired
    private TrafficPushApiService trafficPushApiService;
    @Autowired
    private ISysconfigService sysconfigService;

    public void send(Map param) {
        try {
            String data = JSONObject.toJSONString(param);
            NetmapPushRequestParams netmapPushRequestParams = new NetmapPushRequestParams();

            Sysconfig netmapPushUrl = sysconfigService.getByKey("api.netmap.push.url");
            if(netmapPushUrl.getUrl() == null || "".equals(netmapPushUrl.getUrl())){
              return;
            }
            // 编码为 UTF-8
            byte[] utf8Bytes = data.getBytes(StandardCharsets.UTF_8);
            String utf8String = new String(utf8Bytes, StandardCharsets.UTF_8);

            netmapPushRequestParams.setData(utf8String);

            netmapPushRequestParams.setNonce(UUID.randomUUID().toString());
            DateTools dateTools = new DateTools();
            netmapPushRequestParams.setTimestamp(dateTools.getTimestamp());

            String result = trafficPushApiService.callNetmapApi(netmapPushUrl.getUrl(),
                    netmapPushRequestParams);

            log.info("测绘推送监管平台 推送单位：{} 结果：{}", param.get("unitName"), result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
