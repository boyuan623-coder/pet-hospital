package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.config.security.LoginUser;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.entity.DoctorSchedule;
import com.petclinic.modules.service.IDoctorScheduleService;
import com.petclinic.modules.vo.DayScheduleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author Boyuan
 * @since 2026-01-27
 */
@RestController
@RequestMapping("/api/schedules")
@RequiredArgsConstructor
public class DoctorScheduleController {

    private final IDoctorScheduleService scheduleService;

    /**
     * 查询医生排班（护士/用户用）
     */
    @GetMapping("/doctor/{doctorId}")
    public Result<List<DoctorSchedule>> listByDoctor(@PathVariable Long doctorId) {
        return Result.success(
                scheduleService.listAvailableByDoctor(doctorId)
        );
    }

    /**
     * ⭐ 医生查看自己一周排班（工作台）
     */
    @GetMapping("/my/week")
    public Result<List<DayScheduleVO>> myWeek() {

        Long doctorId =
                SecurityUtils.getLoginUser().getUser().getId();

        return Result.success(
                scheduleService.getMyWeekSchedule(doctorId)
        );
    }

    /**
     * ⭐ 管理员新增/修改排班
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> save(@RequestBody DoctorSchedule schedule) {

        scheduleService.saveSchedule(schedule);

        return Result.success();
    }

    /**
     * ⭐ 管理员删除排班
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {

        scheduleService.removeById(id);

        return Result.success();
    }

    /**
     * ⭐ 查询某医生某天的号源情况（护士预约用）
     */
    @GetMapping("/doctor/{doctorId}/day")
    public Result<DayScheduleVO> day(
            @PathVariable Long doctorId,
            @RequestParam String date) {

        return Result.success(
                scheduleService.getDoctorDaySchedule(doctorId, LocalDate.parse(date))
        );
    }

}
