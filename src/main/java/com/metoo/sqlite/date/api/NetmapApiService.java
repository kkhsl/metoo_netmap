package com.metoo.sqlite.date.api;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.github.pagehelper.util.StringUtil;
import com.metoo.sqlite.dto.AutoServeyProbeDTO;
import com.metoo.sqlite.dto.SessionInfoDto;
import com.metoo.sqlite.entity.*;
import com.metoo.sqlite.manager.utils.jx.EncrypUtils;
import com.metoo.sqlite.manager.utils.jx.UnitDataUtils;
import com.metoo.sqlite.model.es.EsQueryService;
import com.metoo.sqlite.service.*;
import com.metoo.sqlite.service.impl.PublicService;
import com.metoo.sqlite.utils.date.DateTools;
import com.metoo.sqlite.utils.encryption.AesEncryptUtils;
import com.metoo.sqlite.utils.file.DataFileWrite;
import com.metoo.sqlite.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @className: NetmapApiService
 * @description:
 * @author: hkk
 * @date: 2025/9/10 16:11
 * @version: 1.0
 * // 推送测绘数据到平台
 *
 */
@Component
public class NetmapApiService {

    @Autowired
    private IProbeService probeService;
    @Autowired
    private ITerminalService terminalService;
    @Autowired
    private ILicenseService licenseService;
    @Autowired
    private AesEncryptUtils aesEncryptUtils;
    @Autowired
    private UnitDataUtils unitDataUtils;

    public String getEncryptedData() {
        String data = getNetmapData();
        String encryptedData = EncrypUtils.encrypt(data);
        return encryptedData;
    }

    // 测绘数据获取
    public String getNetmapData(){
        String unitName = "";
        Map data = new HashMap();
        data.put("areaInfo", new HashMap<>());
        List<License> licenseList = this.licenseService.query();
        if (licenseList.size() > 0) {
            String date = getDate();
            License obj = licenseList.get(0);
            try {
                String licenseInfo = this.aesEncryptUtils.decrypt(obj.getLicense());
                System.out.println("====licenseInfo:" + licenseInfo);
                LicenseVo license = JSONObject.parseObject(licenseInfo, LicenseVo.class);

                Map areaInfo = new HashMap();
                areaInfo.put("unitId", license.getUnit_id());
                areaInfo.put("unit", license.getUnit());
                areaInfo.put("area", license.getArea());
                areaInfo.put("city", license.getCity());
                areaInfo.put("version", license.getVersion());
                areaInfo.put("date", date);
                data.put("areaInfo", areaInfo);
                unitName = license.getUnit();
            } catch (Exception e) {
                e.printStackTrace();
            }
            data.put("probe", getTerminal(date));
        }


        String json = JSONObject.toJSONString(data, SerializerFeature.WriteMapNullValue);
        String encryptedData = EncrypUtils.encrypt(json);
        Map result = new HashMap();
        result.put("unitName", unitName);
        result.put("content", encryptedData);
        return JSONObject.toJSONString(result);
    }

    public static String getDate() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String date = simpleDateFormat.format(new Date());
        return date;
    }

    public List<Map> getProbe(){
        List<Map> list = new ArrayList<>();
        List<Probe> probes = this.probeService.selectObjBackByMap(Collections.emptyMap());
        if(probes != null && !probes.isEmpty()){
            for (Probe probe : probes) {
                Map map = new HashMap();
                map.put("ipv4Addr", probe.getIp_addr());
                map.put("ipv6Addr", probe.getIpv6());
                map.put("mac", probe.getMac());
                map.put("macVender", probe.getMac_vendor());
                map.put("osGen", probe.getOs_gen());
                map.put("scanTime", probe.getScan_time());
                map.put("deviceType", probe.getDevice_type());
                list.add(map);
            }
            return list;
        }
        return new ArrayList<>();
    }


    public List<Map> getTerminal(String scanTime){
        List<Map> list = new ArrayList<>();
        List<Terminal> terminals = this.terminalService.selectObjByMap(Collections.emptyMap());
        if(terminals != null && !terminals.isEmpty()){
            for (Terminal terminal : terminals) {
                Map map = new HashMap();
                map.put("ipv4Addr", terminal.getIpv4addr());
                map.put("ipv6Addr", terminal.getIpv6addr());
                map.put("mac", terminal.getMac());
                map.put("macVender", terminal.getMacvendor());
                map.put("osGen", terminal.getOs());
                map.put("scanTime", scanTime);
                map.put("deviceType", "terminal");
                list.add(map);
            }
            return list;
        }
        return new ArrayList<>();
    }

    /**
     * 获取上传数据并生成文件
     * @return
     */
    public File getUploadFile(Long unitId,String model){
        try {
            String fileData= unitDataUtils.getData(false,model);
             String encryptedData = EncrypUtils.encrypt(fileData);
            if(unitId==null){
                unitId=this.licenseService.queryUnitId();
            }
            String fileName = unitId +"_sy"+".txt";
           return DataFileWrite.writeAndGetFile(encryptedData, fileName);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
