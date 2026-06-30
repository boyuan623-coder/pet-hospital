package com.petclinic.modules.controller;

import com.petclinic.common.result.Result;
import com.petclinic.modules.config.security.AuthorizationHelper;
import com.petclinic.modules.config.security.LoginUser;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.entity.Drug;
import com.petclinic.modules.entity.DrugStock;
import com.petclinic.modules.entity.DrugStockLog;
import com.petclinic.modules.service.IDrugService;
import com.petclinic.modules.service.IDrugStockLogService;
import com.petclinic.modules.service.IDrugStockService;
import com.petclinic.modules.vo.DrugVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drugs")
@RequiredArgsConstructor
public class DrugController {

    private final IDrugService drugService;
    private final IDrugStockService stockService;
    private final IDrugStockLogService logService;

    @GetMapping
    public Result<List<DrugVO>> list() {
        LoginUser loginUser = SecurityUtils.getLoginUser();

        List<DrugVO> list = drugService.listWithStock();

        if (AuthorizationHelper.isDoctor(loginUser)) {
            list = list.stream()
                    .filter(d -> d.getStatus() == 1)
                    .toList();
        }

        list.forEach(d ->
                d.setLowStock(d.getQuantity() <= d.getWarningThreshold())
        );
        return Result.success(list);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','NURSE')")
    public Result<?> create(@RequestBody Drug drug) {
        drugService.save(drug);

        DrugStock stock = new DrugStock();
        stock.setDrugId(drug.getId());
        stock.setQuantity(0);
        stockService.save(stock);

        return Result.success();
    }

    @PutMapping("/{drugId}/stock/increase")
    @PreAuthorize("hasAnyRole('ADMIN','NURSE')")
    public Result<?> increase(@PathVariable Long drugId,
                              @RequestParam Integer amount) {
        stockService.increase(drugId, amount);
        return Result.success();
    }

    @PutMapping("/{drugId}/stock/decrease")
    @PreAuthorize("hasRole('DOCTOR')")
    public Result<?> decrease(@PathVariable Long drugId,
                              @RequestParam Integer amount) {
        stockService.decrease(drugId, amount);
        return Result.success();
    }

    @GetMapping("/{drugId}/stock-logs")
    @PreAuthorize("hasAnyRole('ADMIN','NURSE')")
    public Result<List<DrugStockLog>> logs(@PathVariable Long drugId) {
        return Result.success(
                logService.lambdaQuery()
                        .eq(DrugStockLog::getDrugId, drugId)
                        .orderByDesc(DrugStockLog::getCreatedAt)
                        .list()
        );
    }
}
