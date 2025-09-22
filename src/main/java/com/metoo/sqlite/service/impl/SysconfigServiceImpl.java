package com.metoo.sqlite.service.impl;

import com.metoo.sqlite.entity.Sysconfig;
import com.metoo.sqlite.mapper.SysconfigMapper;
import com.metoo.sqlite.service.ISysconfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @className: SysconfigServiceImpl
 * @description:
 * @author: hkk
 * @date: 2025/9/13 16:20
 * @version: 1.0
 */
@Service
@Transactional
public class SysconfigServiceImpl implements ISysconfigService {

    @Autowired
    private SysconfigMapper sysconfigMapper;

    @Override
    public Sysconfig getByKey(String configKey) {
        return sysconfigMapper.selectByKey(configKey);
    }

}
