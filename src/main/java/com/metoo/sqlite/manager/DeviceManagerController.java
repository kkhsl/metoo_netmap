package com.metoo.sqlite.manager;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.util.StringUtil;
import com.metoo.sqlite.dto.DeviceDTO;
import com.metoo.sqlite.entity.Device;
import com.metoo.sqlite.entity.DeviceType;
import com.metoo.sqlite.entity.DeviceVendor;
import com.metoo.sqlite.gather.common.PyCommandBuilder;
import com.metoo.sqlite.gather.utils.PyExecUtils;
import com.metoo.sqlite.service.IDeviceService;
import com.metoo.sqlite.service.IDeviceTypeService;
import com.metoo.sqlite.service.IDeviceVendorService;
import com.metoo.sqlite.utils.Global;
import com.metoo.sqlite.utils.ResponseUtil;
import com.metoo.sqlite.utils.muyun.MuyunService;
import com.metoo.sqlite.utils.panabit.PanabitSendMsgUtils.PanabitService;
import com.metoo.sqlite.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author HKK
 * @version 1.0
 * @date 2024-06-22 14:53
 */
@Api(tags = "设备管理 DeviceManagerController")
@Slf4j
@RequestMapping("/admin/device")
@RestController
public class DeviceManagerController {

    @Autowired
    private IDeviceService deviceService;
    @Autowired
    private IDeviceTypeService deviceTypeService;
    @Autowired
    private IDeviceVendorService deviceVendorService;
    @Autowired
    private PyExecUtils pyExecUtils;
    @Autowired
    private PanabitService panabitService;
    @Autowired
    private MuyunService muyunService;

    @ApiOperation("设备列表")
    @PostMapping("/list")
    private Result list(@RequestBody DeviceDTO dto) {
        Result result = this.deviceService.selectObjConditionQuery(dto);
        return result;
    }

    @ApiOperation("保存")
    @PostMapping("/save")
    private Result save(@RequestBody Device instance) {
        Result result = this.deviceService.save(instance);
        return result;
    }

    @ApiOperation("批量保存")
    @PostMapping("/batch/save")
    private Result batchSave(@RequestBody List<Device> devices) {
        if (devices.size() > 0) {
            Result result = this.deviceService.batchSave(devices);
            return result;
        }
        return ResponseUtil.ok();
    }

    @ApiOperation("编辑")
    @GetMapping("/modify")
    public Result modify(@RequestParam Integer id) {
        Result result = this.deviceService.modify(id);
        return ResponseUtil.ok(result);
    }

    @ApiOperation("删除")
    @DeleteMapping("/delete")
    public Result delete(@RequestParam String ids) {
        Result result = this.deviceService.delete(ids);
        return result;
    }


    @ApiOperation("测试")
    @GetMapping("/test")
    public Result test(@RequestParam Integer id) {
        boolean flag = false;
        Device device = this.deviceService.selectObjById(id);

        log.info("Test ====================== " + JSONObject.toJSONString(device));

        if (device != null) {
//            if (device.getLoginType() != null) {
//                if (device.getLoginType().equals("ssh") || device.getLoginType().equals("telnet")) {
//                    flag = deviceTestPy(device);
//                } else if(device.getLoginType().equals("gw")
//                        && device.getLoginType().equals("telnet")
//                        && (device.getDeviceVendorAlias().equals("huawei") || device.getDeviceVendorAlias().equals("h3c"))){
//                    device.setDeviceTypeAlias("firewall");
//
//                    flag = this.deviceTestPy(device);
//
//                }else if (device.getLoginType().equals("api")) {
//                    log.info("Test ====================== API");
//                    flag = this.deviceTestPanabit(device);
//                }
//            }

            if (device.getLoginType() != null) {
                if (device.getLoginType().equals("ssh") || device.getLoginType().equals("telnet")) {
                    flag = deviceTestPy(device);
                } else if (device.getLoginType().equals("api") && device.getDeviceVendorAlias().equals("pana")) {

                    log.info("Test ====================== API");
                    flag = this.deviceTestPanabit(device);
                } else if (device.getLoginType().equals("api") && device.getDeviceVendorAlias().equals("muyun")) {
                    log.info("Test ====================== API");
                    flag = this.deviceTestMuyun(device);
                }

            }
        }
        return ResponseUtil.ok(flag);
    }


    // 有没有boolean拆箱问题
    public boolean deviceTestPanabit(Device device) {
        String result = this.panabitService.load_ipobj_list("all", device.getIp(),
                device.getLoginPort(), device.getLoginName(), device.getLoginPassword().replaceAll("^\"|\"$", ""));
        log.info("Api result ================ " + result);
        if (StringUtil.isNotEmpty(result)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }
    public boolean deviceTestMuyun(Device device) {
        String result = this.muyunService.getArp(device.getIp(),
                Integer.parseInt(device.getLoginPort()), device.getLoginName(), device.getLoginPassword().replaceAll("^\"|\"$", ""));
        log.info("Api result ================ " + result);
        if (StringUtil.isNotEmpty(result)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    public static void main(String[] args) {
        String password = "\"123456789\"";
        String result = password.replaceAll("^\"|\"$", "");
        System.out.println(result);
    }

    public boolean deviceTestVendor(Device device) {
        String result = this.panabitService.load_ipobj_list("all", device.getIp(),
                device.getLoginPort(), device.getLoginName(), device.getLoginPassword());
        if (StringUtil.isNotEmpty(result)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    public boolean deviceTestPy(Device device) {
        if (device.getDeviceTypeId() != null
                && !device.getDeviceTypeId().equals("")) {
            DeviceType deviceType = this.deviceTypeService.selectObjById(device.getDeviceTypeId());
            if (deviceType != null) {
                device.setDeviceTypeName(deviceType.getName());
                device.setDeviceTypeAlias(deviceType.getAlias());
            }
        }
        if (device.getDeviceVendorId() != null
                && !device.getDeviceVendorId().equals("")) {
            DeviceVendor deviceVendor = this.deviceVendorService.selectObjById(device.getDeviceVendorId());
            if (deviceVendor != null) {
                device.setDeviceVendorName(deviceVendor.getName());
                device.setDeviceVendorAlias(deviceVendor.getAlias());
                if(StringUtil.isNotEmpty(deviceVendor.getDeviceTypeAlias())){
                    device.setDeviceTypeAlias(deviceVendor.getDeviceTypeAlias());
                }
            }
        }
        PyCommandBuilder pyCommand = new PyCommandBuilder();
//        pyCommand.setVersion(Global.py_name);
        pyCommand.setPath(Global.PYPATH);
//        pyCommand.setPy_prefix("-W ignore");
        pyCommand.setName("main.exe");
        pyCommand.setParams(new String[]{
                device.getDeviceVendorAlias(),
                device.getDeviceTypeAlias(),
                device.getIp(),
                device.getLoginType(),
                device.getLoginPort(),
                device.getLoginName(),
                device.getLoginPassword(), "test"});
        String result = this.pyExecUtils.exec(pyCommand);

        if (StringUtil.isNotEmpty(result)) {
            try {
                result = result.replaceAll("[\n\r]", "");
                return Boolean.valueOf(result);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return Boolean.FALSE;
    }

}