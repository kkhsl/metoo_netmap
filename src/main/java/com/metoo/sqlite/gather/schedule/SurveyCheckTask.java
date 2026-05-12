package com.metoo.sqlite.gather.schedule;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.util.StringUtil;
import com.metoo.sqlite.date.api.AutoSurveyApiService;
import com.metoo.sqlite.date.api.AutoSurveyUploadApiService;
import com.metoo.sqlite.date.api.NetmapApiService;
import com.metoo.sqlite.date.api.NetmapResultPushApiUtils;
import com.metoo.sqlite.entity.License;
import com.metoo.sqlite.service.ILicenseService;
import com.metoo.sqlite.service.impl.GatherAllInOneService;
import com.metoo.sqlite.utils.ResponseUtil;
import com.metoo.sqlite.utils.encryption.AesEncryptUtils;
import com.metoo.sqlite.utils.license.SystemInfoUtils;
import com.metoo.sqlite.vo.LicenseVo;
import com.metoo.sqlite.vo.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.io.File;
import java.util.List;
import java.util.concurrent.ScheduledFuture;

@Component
@Slf4j
public class SurveyCheckTask {
    @Resource
    private ILicenseService licenseService;
    @Resource
    private AesEncryptUtils aesEncryptUtils;

    @Resource
    private NetmapResultPushApiUtils netmapResultPushApiUtils;
    @Resource
    private NetmapApiService netmapApiService;
    @Resource
    private AutoSurveyUploadApiService uploadApiService;

    // ====================== 核心配置 ======================
    // 默认30分钟（0 0/30 * * * ?）
    private static final long DEFAULT_SCAN_INTERVAL = 30L;

    // 多线程安全
    private volatile long currentScanInterval = DEFAULT_SCAN_INTERVAL;
    private volatile ScheduledFuture<?> scheduledFuture;
    // ====================== 注入 TaskScheduler ======================
    private final TaskScheduler taskScheduler;
    private final AutoSurveyApiService autoSurveyApiService;
    private final GatherAllInOneService allInOneService;

    // 构造注入
    public SurveyCheckTask(TaskScheduler taskScheduler,
                           AutoSurveyApiService autoSurveyApiService,
                           GatherAllInOneService allInOneService) {
        this.taskScheduler = taskScheduler;
        this.autoSurveyApiService = autoSurveyApiService;
        this.allInOneService = allInOneService;
    }

    // ====================== 初始化：0分开始，每30分钟执行一次 ======================
    @PostConstruct
    public void init() {
        log.info("===== 自动测绘检测定时任务初始化，默认频率：30分钟/次 =====");
        restartTask();
    }

    // ====================== 线程安全：重启定时任务 ======================
    private synchronized void restartTask() {
        // 取消旧任务
        if (scheduledFuture != null) {
            scheduledFuture.cancel(false);
        }

        // 固定 0 分开始执行
        String cron = "0 0/" + currentScanInterval + " * * * ?";
        scheduledFuture = taskScheduler.schedule(this::checkSurvey, new CronTrigger(cron));
        log.info("===== 定时任务已重启，频率：{} 分钟，cron：{} =====", currentScanInterval, cron);
    }

    // ====================== 业务逻辑 ======================
    public void checkSurvey() {

        log.info("====================================客户端检测服务器是否需要执行==========================");
        try {
            long unitId=getUnitId();
            String checkResult = autoSurveyApiService.call(autoSurveyApiService.checkParam(unitId));
            log.info("====================================自动测绘检测接口返回结果==========================:{}", checkResult);

            if (StrUtil.isNotEmpty(checkResult)) {
                JSONObject json = JSONObject.parseObject(checkResult);
                Long needSurvey = json.getLong("needSurvey");
                Long scanInterval = json.getLong("scanInterval");

                // 动态更新频率
                if (scanInterval != null && scanInterval > 1 && !scanInterval.equals(currentScanInterval)) {
                    log.info("===== 心跳频率更新：{} → {} 分钟 =====", currentScanInterval, scanInterval);
                    this.currentScanInterval = scanInterval;
                    restartTask();
                }

                // 需要执行测绘
                if (Long.valueOf(0).equals(needSurvey)) {
                    Result startResult = allInOneService.startGather(2);
                    if (startResult.getCode() != null && startResult.getCode() == 200) {
                        // 测绘完成，自动上传
                        File uploadFile = netmapApiService.getUploadFile(unitId,"1");
                        String result = uploadApiService.uploadFile(uploadFile);
                        if (StrUtil.isNotEmpty(result)) {
                            JSONObject responseJson = JSONObject.parseObject(result);
                            if (responseJson.getInteger("code") == 200 && responseJson.getBoolean("success")) {
                                // API调用成功
                                log.info("自动测绘结果推送成功");
                            } else {
                                // API调用失败
                                log.error("自动测绘结果推送失败");
                            }
                        }
                    }
                    log.info("====================================开始执行检测==========================:{}", JSONUtil.toJsonStr(startResult));
                }
            }
        } catch (Exception e) {
            log.error("客户端检测服务器是否需要执行测绘定时任务失败：", e);
        }
        log.info("====================================客户端检测服务器是否需要执行测绘定时任务结束==========================");
    }

    // 安全销毁
    @PreDestroy
    public synchronized void destroy() {
        if (scheduledFuture != null) {
            scheduledFuture.cancel(false);
        }
    }

    /**
     * 获取单位编码
     *
     * @return
     */
    private Long getUnitId() throws Exception {
        List<License> licenseList = licenseService.query();
        if (licenseList.size() <= 0) {
            log.error("未经授权，不允许测绘");
            return null;
        }
        License obj = licenseList.get(0);
        String uuid = SystemInfoUtils.getWindowsBiosUUID();
        if (!uuid.equals(obj.getSystemSN())) {
            log.error("未经授权，不允许测绘");
            return null;
        }
        String licenseInfo = aesEncryptUtils.decrypt(obj.getLicense());
        if (StringUtil.isEmpty(licenseInfo)) {
            log.error("未经授权，不允许测绘");
            return null;
        }
        LicenseVo license = JSONObject.parseObject(licenseInfo, LicenseVo.class);
        return NumberUtil.isNumber(license.getUnit_id()) ? Long.parseLong(license.getUnit_id()) : 1L;
    }


}
