package com.metoo.sqlite.mapper;

import com.metoo.sqlite.entity.ProbeFinal;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @className: ProbeFinalMapper
 * @description:
 * @author: hkk
 * @date: 2026/5/12 17:57
 * @version: 1.0
 */
@Mapper
public interface ProbeFinalMapper {

    /**
     * 根据MAC地址查询（精确匹配）
     */
    List<ProbeFinal> selectByMac(@Param("mac") String mac);


}
