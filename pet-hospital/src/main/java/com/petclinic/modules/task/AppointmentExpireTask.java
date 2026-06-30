package com.petclinic.modules.task;

import com.petclinic.modules.service.IAppointmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 预约过期任务调度类
 * 定时检查并关闭超时未支付的预约记录
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AppointmentExpireTask {

    private final IAppointmentService appointmentService;

    /**
     * 定时执行预约过期处理
     * 每分钟执行一次（fixedDelay = 60000 毫秒）
     * 调用预约服务的 expireUnpaid() 方法关闭超时未支付的预约
     */
    @Scheduled(fixedDelay = 60000)
    public void expireAppointments() {
        try {
            appointmentService.expireUnpaid();
        } catch (Exception e) {
            log.error("关闭超时未支付预约失败", e);
        }
    }
}
