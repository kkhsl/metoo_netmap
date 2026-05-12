package com.metoo.sqlite.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class AutoServeyProbeDTO {

        @JsonProperty("ipAddr")
        private String ipAddr;

        @JsonProperty("ipv6")
        private String ipv6;

        @JsonProperty("mac")
        private String mac;

        @JsonProperty("macVendor")
        private String macVendor;

        @JsonProperty("osFamily")
        private String osFamily;

        @JsonProperty("osGen")
        private String osGen;
    // 保持String类型，或使用LocalDateTime
        @JsonProperty("scanTime")
        private String scanTime;

        @JsonProperty("deviceType")
        private String deviceType;

        @JsonProperty("evidence")
        private String evidence;
    // 测绘状态，0主动测绘，1被动测绘
        @JsonProperty("model")
        private String model;
    // 电信标识，1电信用户，0非电信用户
        @JsonProperty("identifier")
        private String identifier;


        @JsonProperty("是否国产化设备：0 - 是，1 - 否")
        private Integer isLocalize;

        // 设备名
        private String equipmentName;
    }
