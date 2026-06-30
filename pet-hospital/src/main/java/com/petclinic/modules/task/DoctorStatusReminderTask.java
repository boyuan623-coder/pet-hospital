package com.petclinic.modules.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.petclinic.modules.entity.DoctorStatus;
import com.petclinic.modules.service.IDoctorStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DoctorStatusReminderTask {

    private final IDoctorStatusService statusService;

    @Scheduled(cron = "0 */30 * * * ?")
    public void remindBusyDoctors() {
        List<DoctorStatus> busyDoctors =
                statusService.list(
                        new LambdaQueryWrapper<DoctorStatus>()
                                .eq(DoctorStatus::getStatus, "BUSY")
                );

        for (DoctorStatus doctor : busyDoctors) {
            log.info("提醒医生 {} 仍处于工作中状态，请确认是否恢复空闲", doctor.getDoctorId());
        }
    }
}
