package com.metoo.sqlite.manager.utils.jx;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.github.pagehelper.util.StringUtil;
import com.metoo.sqlite.dto.AutoServeyProbeDTO;
import com.metoo.sqlite.dto.SessionInfoDto;
import com.metoo.sqlite.entity.*;
import com.metoo.sqlite.model.es.EsQueryService;
import com.metoo.sqlite.service.*;
import com.metoo.sqlite.service.impl.PublicService;
import com.metoo.sqlite.utils.date.DateTools;
import com.metoo.sqlite.utils.encryption.AesEncryptUtils;
import com.metoo.sqlite.utils.file.DataFileWrite;
import com.metoo.sqlite.utils.net.Ipv4Utils;
import com.metoo.sqlite.utils.net.Ipv6Utils;
import com.metoo.sqlite.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class UnitDataUtils {

    @Autowired
    private IGatewayInfoService gatewayInfoService;
    @Autowired
    private ITerminalService terminalService;
    @Autowired
    private IDeviceService deviceService;
    @Autowired
    private IDeviceScanService deviceScanService;
    @Autowired
    private ILicenseService licenseService;
    @Autowired
    private AesEncryptUtils aesEncryptUtils;
    @Autowired
    private EsQueryService esQuery;
    @Autowired
    private PublicService publicService;
    @Autowired
    private IUnitSubnetService unitSubnetService;
    @Autowired
    private IAreaService areaService;
    @Autowired
    private IProbeService probeService;
    @Autowired
    private IProbeFinalService probeFinalService;

    public static String getDate() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String date = simpleDateFormat.format(new Date());
        return date;
    }

    public String getEncryptedData() {
        String encryptedData = "";

        String data = getData(false,"0");

        try {
            encryptedData = EncrypUtils.encrypt(data);

            String fileName = "encrypt.txt";
            String unitName = this.licenseService.queryUnitName();
            if(!"".equals(unitName)){
                fileName = unitName + ".txt";
            }

            DataFileWrite.write(encryptedData, fileName);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return encryptedData;
    }

    public String getEncryptedDataByUnit() {
        String encryptedData = "";

        List<UnitSubnet> unitSubnets = this.unitSubnetService.selectObjByMap(null);
        if(unitSubnets.size() > 0){

            List<Terminal> terminalList = this.terminalService.selectObjByMap(null);

            List<DeviceScan> deviceScanList = this.deviceScanService.selectObjByMap(null);

            List<Probe> probeList = this.probeService.selectObjByMap(null);

//            if (deviceList.size() > 0) {
//                for (DeviceScan deviceScan : deviceScanList) {
//                    DeviceScanInfoVo vo = new DeviceScanInfoVo(deviceScan.getDevice_ipv4(),
//                            deviceScan.getDevice_ipv6(), deviceScan.getDevice_product());
//                    lsit4.add(vo);
//                }
//            }

            for (UnitSubnet unitSubnet : unitSubnets) {

                List<TerminalInfoVo> terminals = new ArrayList();

                List<DeviceScanInfoVo> deviceScans = new ArrayList();

                List<Probe> probes = new ArrayList();

                List<Integer> ids = new ArrayList();

                List<Integer> probeIds = new ArrayList();

                if(StringUtil.isNotEmpty(unitSubnet.getIpv4Subnet())){
                    if (terminalList.size() > 0) {
                        String[] cidrs = unitSubnet.getIpv4Subnet().split(",");
                        for (String cidr : cidrs) {

                            for (Terminal terminal : terminalList) {
                                if(StringUtil.isNotEmpty(terminal.getIpv4addr())){
                                    if(Ipv4Utils.ipIsInNet(terminal.getIpv4addr(), cidr)){
                                        TerminalInfoVo vo = null;
                                        if("2".equals(terminal.getActive_port())){
                                            vo = new TerminalInfoVo(terminal.getMac(), null, null, terminal.getOs(),
                                                    terminal.getIpv4addr(), terminal.getIpv6addr(), terminal.getMacvendor(), terminal.getManufacturer(),
                                                    terminal.getModel(), terminal.getOs1(), terminal.getOs_name(), terminal.getCpu(), terminal.getMac_addresses());
                                        }else{
                                            vo = new TerminalInfoVo(terminal.getMac(), terminal.getService(), terminal.getActive_port(), terminal.getOs(),
                                                    terminal.getIpv4addr(), terminal.getIpv6addr(), terminal.getMacvendor(), terminal.getManufacturer(),
                                                    terminal.getModel(), terminal.getOs1(), terminal.getOs_name(), terminal.getCpu(), terminal.getMac_addresses());
                                        }
                                        terminals.add(vo);
                                        ids.add(terminal.getId());
                                    }
                                }
                            }

                            for (DeviceScan deviceScan : deviceScanList) {
                                if(StringUtil.isNotEmpty(deviceScan.getDevice_ipv4())){
                                    if(Ipv4Utils.ipIsInNet(deviceScan.getDevice_ipv4(), cidr)){
                                        DeviceScanInfoVo vo = new DeviceScanInfoVo(deviceScan.getDevice_ipv4(),
                                                deviceScan.getDevice_ipv6(), deviceScan.getDevice_product(), deviceScan.getMac(), deviceScan.getMacVendor());
                                        deviceScans.add(vo);
                                        ids.add(deviceScan.getId());
                                    }
                                }
                             }

                             if(probeList.size() > 0){
                                 for (Probe probe : probeList) {
                                     if(probe.getIp_addr()!= null && StringUtil.isNotEmpty(probe.getIp_addr())) {
                                         if(Ipv4Utils.ipIsInNet(probe.getIp_addr(), cidr)){
                                             probes.add(probe);
                                             probeIds.add(probe.getId());
                                         }
                                    }
                                 }
                             }


                        }
                    }
                }

                if(StringUtil.isNotEmpty(unitSubnet.getIpv6Subnet())){
                    if (terminalList.size() > 0) {
                        String[] cidrs = unitSubnet.getIpv6Subnet().split(",");
                        for (String cidr : cidrs) {

                            for (Terminal terminal : terminalList) {
                                if(StringUtil.isNotEmpty(terminal.getIpv6addr())){
                                    if(!ids.contains(terminal.getId())){
                                        if(Ipv6Utils.isIPv6InCIDR(terminal.getIpv6addr(), cidr)){
                                            TerminalInfoVo vo = null;
                                            if("2".equals(terminal.getActive_port())){
                                                vo = new TerminalInfoVo(terminal.getMac(), null, null, terminal.getOs(),
                                                        terminal.getIpv4addr(), terminal.getIpv6addr(), terminal.getMacvendor(), terminal.getManufacturer(),
                                                        terminal.getModel(), terminal.getOs1(), terminal.getOs_name(), terminal.getCpu(), terminal.getMac_addresses());
                                            }else{
                                                vo = new TerminalInfoVo(terminal.getMac(), terminal.getService(), terminal.getActive_port(), terminal.getOs(),
                                                        terminal.getIpv4addr(), terminal.getIpv6addr(), terminal.getMacvendor(), terminal.getManufacturer(),
                                                        terminal.getModel(), terminal.getOs1(), terminal.getOs_name(), terminal.getCpu(), terminal.getMac_addresses());
                                            }
                                            terminals.add(vo);
                                        }
                                    }
                                }
                            }

                            if(deviceScanList.size() > 0){
                                for (DeviceScan deviceScan : deviceScanList) {
                                    if(StringUtil.isNotEmpty(deviceScan.getDevice_ipv6())){
                                        if(StringUtil.isNotEmpty(deviceScan.getDevice_ipv6())){
                                            DeviceScanInfoVo vo = new DeviceScanInfoVo(deviceScan.getDevice_ipv4(),
                                                    deviceScan.getDevice_ipv6(), deviceScan.getDevice_product(), deviceScan.getMac(), deviceScan.getMacVendor());
                                            deviceScans.add(vo);
                                        }
                                    }
                                }
                            }
                            if(probeList.size() > 0){
                                for (Probe probe : probeList) {
                                    if(probe.getIpv6()!= null && StringUtil.isNotEmpty(probe.getIpv6())) {
                                        if(!probeIds.contains(probe.getId())){
                                            if(Ipv6Utils.isIPv6InCIDR(probe.getIp_addr(), cidr)){
                                                probes.add(probe);
                                            }
                                        }
                                    }
                                }
                            }

                        }
                    }
                }
                String data = getData2(terminals, deviceScans, probes, unitSubnet.getName());
                try {
                    encryptedData = EncrypUtils.encrypt(data);
                    String time = DateTools.getCurrentDate();
                    String fileName = "encrypt" + time + ".txt";
                    String unitName = unitSubnet.getName();
                    if(!"".equals(unitName)){
                        fileName = unitName + time + ".txt";
                    }
                    DataFileWrite.write(encryptedData, fileName);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

        }else{
            String data = getData(true,"1");
            try {
                encryptedData = EncrypUtils.encrypt(data);
                String time = DateTools.getCurrentDate();
                String fileName = "encrypt" + time + ".txt";
                String unitName = this.licenseService.queryUnitName();
                if(!"".equals(unitName)){
                    fileName = unitName + time + ".txt";
                }
                DataFileWrite.write(encryptedData, fileName);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return encryptedData;
    }


    /**
     * {
     *
     * 	"unit": "南昌大学",
     * 	"area": "省直",
     * 	"city": "省直单位"
     * }
     * @param terminalInfo
     * @param unitName
     * @return
     */
    public String getData2(List terminalInfo, List deviceScanInfo, List probes, String unitName) {
        Map data = new HashMap();

        data.put("areaInfo", new HashMap<>());
        data.put("gatewayInfo", new ArrayList<>());
        data.put("deviceInfo", new ArrayList<>());
        data.put("deviceScanInfo", new ArrayList<>());
        data.put("terminalInfo", new ArrayList<>());
//        data.put("probe", getProbe());

        data.put("probe", probes);

        try {
            List<GatewayInfo> gatewayInfoList = this.gatewayInfoService.selectObjByMap(null);
            List<GatewayInfoVo> list1 = new ArrayList();
            if (gatewayInfoList.size() > 0) {
                //                gatewayInfoList.forEach();
                for (GatewayInfo gatewayInfo : gatewayInfoList) {
                    GatewayInfoVo vo = new GatewayInfoVo(gatewayInfo.getOperator(), gatewayInfo.getPort(), gatewayInfo.getIp_address()
                            , gatewayInfo.getIpv6_address(), gatewayInfo.getDeviceName());

                    list1.add(vo);
                }
            }
            data.put("gatewayInfo", list1);

            data.put("terminalInfo", terminalInfo);

            List<Device> deviceList = this.deviceService.selectObjByMap(null);
            List<DeviceInfoVo> list3 = new ArrayList();
            if (deviceList.size() > 0) {
                for (Device device : deviceList) {
                    DeviceInfoVo vo = new DeviceInfoVo(device.getModel(), device.getDeviceTypeId().toString(), device.getDeviceVendorId().toString(), device.getVersion(),
                            device.getName(), device.getIp(), device.getIpv6_address(), device.getIpv6Forward(), device.getIpv6_keyword(), device.getIpv6Addrcount());
                    list3.add(vo);
                }
            }
            data.put("deviceInfo", list3);

//            List<DeviceScan> deviceScanList = this.deviceScanService.selectObjByMap(null);
//            List<DeviceScanInfoVo> lsit4 = new ArrayList();
//            if (deviceList.size() > 0) {
//                for (DeviceScan deviceScan : deviceScanList) {
//                    DeviceScanInfoVo vo = new DeviceScanInfoVo(deviceScan.getDevice_ipv4(),
//                            deviceScan.getDevice_ipv6(), deviceScan.getDevice_product());
//                    lsit4.add(vo);
//                }
//            }
            data.put("deviceScanInfo", deviceScanInfo);

            data.put("sessionInfo", null);
            boolean flag = this.deviceService.verifyLogDevice();
            if(!flag){
                // 补充es查询后数据
                String beginTime = DateTools.getCreateTime();
                int temLogId = publicService.createSureyingLog("日志分析", beginTime, 1, null, 9);
                try {
                    SessionInfoDto SessionInfoDto = esQuery.querySessionInfo();
                    data.put("sessionInfo", SessionInfoDto);
                    publicService.updateSureyingLog(temLogId, 2);
                } catch (Exception e) {
                    e.printStackTrace();
                    publicService.updateSureyingLog(temLogId, 3);
                }
            }

            List<License> licenseList = this.licenseService.query();
            if (licenseList.size() > 0) {
                License obj = licenseList.get(0);

                String licenseInfo = this.aesEncryptUtils.decrypt(obj.getLicense());
                System.out.println("====licenseInfo:" + licenseInfo);
                LicenseVo license = JSONObject.parseObject(licenseInfo, LicenseVo.class);

                Area unit = this.areaService.selectObjByName(unitName);
                if(unit != null){
                    Map areaInfo = new HashMap();
                    areaInfo.put("unitId", unit.getUnit_id());
                    areaInfo.put("unit", unit.getName());
                    Area area = this.areaService.selectObjById(unit.getParentId());
                    areaInfo.put("area", area.getName());
                    Area city = this.areaService.selectObjById(area.getParentId());
                    areaInfo.put("city", city.getName());
                    areaInfo.put("version", license.getVersion());
                    areaInfo.put("date", getDate());
                    data.put("areaInfo", areaInfo);
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String json = JSONObject.toJSONString(data, SerializerFeature.WriteMapNullValue);
        return json;
////        写入文件
//        try {
//            // 创建一个 ObjectMapper 实例
//            ObjectMapper mapper = new ObjectMapper();
//            // 创建一个带有默认漂亮打印功能的 ObjectWriter 实例
//            ObjectWriter writer = mapper.writerWithDefaultPrettyPrinter();
//            String jsonString = writer.writeValueAsString(data);
//            DataFileWrite.write(jsonString, "unencrypt.txt");
//        } catch (JsonProcessingException e) {
//            e.printStackTrace();
//        }


//        org.json.JSONObject jsonObject = new org.json.JSONObject(new JSONTokener(org.json.JSONObject.valueToString(data)));
//        String formattedJson = jsonObject.toString(4); // 缩进4个空格
//        String jsonString = JSONObject.toJSONString(data, SerializerFeature.PrettyFormat, SerializerFeature.WriteMapNullValue);
//        String jsonString = ObjectWriter.writerWithDefaultPrettyPrinter(data, SerializerFeature.PrettyFormat, SerializerFeature.WriteMapNullValue);

    }

    public String getData(boolean needFlag,String model) {
        Map data = new HashMap();
        data.put("areaInfo", new HashMap<>());
        LicenseVo license;
        try {
            // areainfo
            List<License> licenseList = this.licenseService.query();
            if (licenseList.size() > 0) {
                License obj = licenseList.get(0);
                String licenseInfo = this.aesEncryptUtils.decrypt(obj.getLicense());
                license = JSONObject.parseObject(licenseInfo, LicenseVo.class);
                    Map areaInfo = new HashMap();
                    areaInfo.put("unitId", license.getUnit_id());
                    areaInfo.put("unit", license.getUnit());
                    areaInfo.put("area", license.getArea());
                    areaInfo.put("city", license.getCity());
                    areaInfo.put("version", license.getVersion());
                    areaInfo.put("date", getDate());
                    data.put("areaInfo", areaInfo);
            }else{
                throw new RuntimeException("获取当前客户端信息出错了");
            }
            data.put("probe", new ArrayList<>());
            List<AutoServeyProbeDTO> probeResultList=new ArrayList<>();
            List<Terminal> terminalList = this.terminalService.selectObjByMap(null);
            Map<String, List<Probe>> groupByMac =new HashMap<>(8);
            List<Probe> probeList = getProbe();
            if(CollUtil.isNotEmpty(probeList)){
             groupByMac = probeList.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.groupingBy(
                            probe -> probe.getMac() == null ? "unknown" : probe.getMac(),
                            LinkedHashMap::new,
                            Collectors.toList()
                    ));
            }
            if(CollUtil.isNotEmpty(probeList)){
                for (Probe probe : probeList) {
                    AutoServeyProbeDTO temp = new AutoServeyProbeDTO();
                    temp.setIpAddr(probe.getIp_addr());
                    temp.setIpv6(probe.getIpv6());
                    temp.setMac(probe.getMac());
                    temp.setMacVendor(probe.getMac_vendor());
                    temp.setOsFamily(probe.getOs_family());
                    temp.setOsGen(probe.getOs_gen());
                    temp.setScanTime(probe.getScan_time());
                    temp.setDeviceType(StringUtil.isEmpty(probe.getDevice_type()) ? "terminal" : probe.getDevice_type());
                    // 佐证数据
                    temp.setEvidence(JSONUtil.toJsonStr(groupByMac.get(probe.getMac())));
                    temp.setModel(model);
                    temp.setIdentifier(StrUtil.isNotEmpty(license.getSupplierId())&& "1".equals(license.getSupplierId())?"1":"0");

                    // 国产化
                    if(probe.getOs_gen() != null && (probe.getOs_gen().toLowerCase().contains("kylin".toLowerCase())
                            || probe.getOs_gen().toLowerCase().contains("deep".toLowerCase())
                            || probe.getOs_gen().toLowerCase().contains("UOS".toLowerCase()))){
                        temp.setIsLocalize(0);
                    }else{
                        temp.setIsLocalize(1);
                    }

                    // 查询probeFinal表，获取设备类型
                    List<ProbeFinal> probeFinals = probeFinalService.selectByMac(probe.getMac());
                    if(probeFinals.size() > 0){
                        String deviceType = probeFinals.get(0).getDeviceType();
                        if(!deviceType.equals("desktop") || !deviceType.equals("server")){
                            temp.setDeviceType("terminal ");
                        }else{
                            temp.setDeviceType(deviceType);
                        }
                    }
                    probeResultList.add(temp);
                }
                data.put("probe", probeResultList);
            }

//            if(CollUtil.isNotEmpty(terminalList)){
//                for (Terminal vo : terminalList) {
//                    AutoServeyProbeDTO temp = new AutoServeyProbeDTO();
//                    temp.setIpAddr(vo.getIpv4addr());
//                    temp.setIpv6(vo.getIpv6addr());
//                    temp.setMac(vo.getMac());
//                    temp.setMacVendor(vo.getMacvendor());
//                    temp.setOsFamily(vo.getOs_name());
//                    temp.setOsGen(vo.getOs());
//                    temp.setScanTime(vo.getCreateTime());
//                    temp.setDeviceType(StringUtil.isEmpty(vo.getDevice_type()) ? "terminal" : vo.getDevice_type());
//                    // 佐证数据
//                    temp.setEvidence(JSONUtil.toJsonStr(groupByMac.get(vo.getMac())));
//                    temp.setModel(model);
//                    temp.setIdentifier(StrUtil.isNotEmpty(license.getSupplierId())&& "1".equals(license.getSupplierId())?"1":"0");
//
//
//                    if(vo.getOs().toLowerCase().contains("kylin".toLowerCase()) || vo.getOs().toLowerCase().contains("deep".toLowerCase())
//                            || vo.getOs().toLowerCase().contains("UOS".toLowerCase()) ){
//                        temp.setIsLocalize(0);
//                    }else{
//                        temp.setIsLocalize(1);
//                    }
//
//                    probeResultList.add(temp);
//                }
//                data.put("probe", probeResultList);
//            }
            if(needFlag) {
                // 标记需要更新日志
                boolean flag = this.deviceService.verifyLogDevice();
                if (!flag) {
                    // 补充es查询后数据
                    String beginTime = DateTools.getCreateTime();
                    int temLogId = publicService.createSureyingLog("日志分析", beginTime, 1, null, 9);
                    try {
                        publicService.updateSureyingLog(temLogId, 2);
                    } catch (Exception e) {
                        e.printStackTrace();
                        publicService.updateSureyingLog(temLogId, 3);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        String json = JSONObject.toJSONString(data, SerializerFeature.WriteMapNullValue);
        return json;
    }

    // probe
    public List<Probe> getProbe(){
        List<Probe> probes = this.probeService.selectObjBackByMap(Collections.emptyMap());
        if(probes != null && !probes.isEmpty()){
            String probeJson = JSONObject.toJSONString(probes, SerializerFeature.WriteNullStringAsEmpty);
            return probes;
        }
       return new ArrayList<>();
    }

}
