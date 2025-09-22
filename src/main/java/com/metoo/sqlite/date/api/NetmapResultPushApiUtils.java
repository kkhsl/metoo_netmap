package com.metoo.sqlite.date.api;

import com.alibaba.fastjson.JSONObject;
import com.metoo.sqlite.entity.Sysconfig;
import com.metoo.sqlite.service.ISysconfigService;
import com.metoo.sqlite.utils.date.DateTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
public class NetmapResultPushApiUtils {
    private final static String URL = "http://182.109.52.105:30012/apisix/blade-xxljob/reformUnit";

    @Autowired
    private TrafficPushApiService trafficPushApiService;
    @Autowired
    private ISysconfigService sysconfigService;


    public String send(String data) {
        try {

            Sysconfig netmapPushUrl = sysconfigService.getByKey("api.netmap.push.url");
            if(netmapPushUrl.getUrl() == null || "".equals(netmapPushUrl.getUrl())){
                return "";
            }
            NetmapPushRequestParams netmapPushRequestParams = new NetmapPushRequestParams();

            // 编码为 UTF-8
            byte[] utf8Bytes = data.getBytes(StandardCharsets.UTF_8);
            String utf8String = new String(utf8Bytes, StandardCharsets.UTF_8);

            netmapPushRequestParams.setData(utf8String);

            netmapPushRequestParams.setNonce(UUID.randomUUID().toString());
            DateTools dateTools = new DateTools();
            netmapPushRequestParams.setTimestamp(dateTools.getTimestamp());

            String result = trafficPushApiService.callNetmapApi(netmapPushUrl.getUrl(),
                    netmapPushRequestParams);

            return result;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

}
