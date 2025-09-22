package com.metoo.sqlite.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @className: Sysconfig
 * @description:
 * @author: hkk
 * @date: 2025/9/13 16:18
 * @version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Sysconfig {

    private Long id;
    private String url;
    private String configKey;
    private String configValue;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

}
