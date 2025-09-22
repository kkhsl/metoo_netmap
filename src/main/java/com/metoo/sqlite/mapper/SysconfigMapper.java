package com.metoo.sqlite.mapper;

import com.metoo.sqlite.entity.Sysconfig;
import org.apache.ibatis.annotations.Select;

/**
 * @className: SysconfigMapper
 * @description:
 * @author: hkk
 * @date: 2025/9/13 16:19
 * @version: 1.0
 */
public interface  SysconfigMapper {

//    @Select("SELECT * FROM metoo_sysconfig WHERE config_key = #{configKey}")
    Sysconfig selectByKey(String configKey);
}
