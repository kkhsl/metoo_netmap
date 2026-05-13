package com.metoo.sqlite.service;

import com.metoo.sqlite.entity.ProbeFinal;

import java.util.List;

/**
 * @className: IProbeFinalService
 * @description:
 * @author: hkk
 * @date: 2026/5/12 17:58
 * @version: 1.0
 */
public interface IProbeFinalService {

    /**
     * 根据MAC地址查询（精确匹配）
     */
    List<ProbeFinal> selectByMac(String mac);

}
