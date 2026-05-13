package com.metoo.sqlite.service.impl;

import com.metoo.sqlite.entity.ProbeFinal;
import com.metoo.sqlite.mapper.ProbeFinalMapper;
import com.metoo.sqlite.service.IProbeFinalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

/**
 * @className: ProbeFinalServiceImpl
 * @description:
 * @author: hkk
 * @date: 2026/5/12 17:59
 * @version: 1.0
 */
@Service
public class ProbeFinalServiceImpl implements IProbeFinalService {

    @Autowired
    private ProbeFinalMapper probeFinalMapper;

    @Override
    public List<ProbeFinal> selectByMac(String mac) {
        if (!StringUtils.hasText(mac)) {
            return Collections.emptyList();
        }
        return probeFinalMapper.selectByMac(mac);
    }

}
