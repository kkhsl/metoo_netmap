package com.metoo.sqlite.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @className: ProbeFinal
 * @description:
 * @author: hkk
 * @date: 2026/5/12 17:56
 * @version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProbeFinal {

    /** IPv4地址 */
    private String ipv4;

    /** IPv6地址 */
    private String ipv6;

    /** MAC地址 */
    private String mac;

    /** 设备类型 */
    private String deviceType;

    /** 操作系统 */
    private String os;

    /** 设备厂商 */
    private String deviceVendor;

    /** 时间 */
    private Date time;


}
