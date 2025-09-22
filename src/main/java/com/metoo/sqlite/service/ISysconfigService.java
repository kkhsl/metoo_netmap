package com.metoo.sqlite.service;

import com.metoo.sqlite.entity.Sysconfig;

/**
 * @className: ISysconfigService
 * @description:
 * @author: hkk
 * @date: 2025/9/13 16:20
 * @version: 1.0
 */
public interface ISysconfigService {

    Sysconfig getByKey(String configKey);
}
