package com.petclinic.modules.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.petclinic.common.result.Result;
import com.petclinic.modules.config.security.AuthorizationHelper;
import com.petclinic.modules.config.security.LoginUser;
import com.petclinic.modules.config.security.SecurityUtils;
import com.petclinic.modules.entity.Pet;
import com.petclinic.modules.mapper.PetMapper;
import com.petclinic.modules.service.IPetService;
import com.petclinic.modules.vo.PetVO;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
public class PetController {

    private final PetMapper petMapper;
    private final IPetService petService;

    @GetMapping("/my")
    public Result<List<PetVO>> myPets() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long ownerId = loginUser.getUser().getId();
        return Result.success(petService.listVOByOwnerId(ownerId));
    }

    @GetMapping("/page")
    public Result<IPage<PetVO>> page(
            @RequestParam Integer page,
            @RequestParam Integer size,
            @RequestParam(required = false) String name
    ) {
        Page<PetVO> p = new Page<>(page, size);
        IPage<PetVO> result = petMapper.selectPetPage(p, name);
        return Result.success(result);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Pet pet) {
        LoginUser loginUser = SecurityUtils.getLoginUser();

        if (AuthorizationHelper.isAdmin(loginUser) && pet.getOwnerId() != null) {
            petService.save(pet);
        } else {
            pet.setOwnerId(loginUser.getUser().getId());
            petService.save(pet);
        }
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody Pet pet) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long currentUserId = loginUser.getUser().getId();

        if (AuthorizationHelper.isAdmin(loginUser)) {
            petService.updateById(pet);
            return Result.success();
        }

        Pet dbPet = petService.getById(pet.getId());
        if (dbPet == null) {
            return Result.error("宠物不存在");
        }
        if (!dbPet.getOwnerId().equals(currentUserId)) {
            return Result.error("无权修改他人宠物信息");
        }

        Pet updatePet = new Pet();
        updatePet.setId(pet.getId());
        updatePet.setName(pet.getName());
        updatePet.setBirthday(pet.getBirthday());

        petService.updateById(updatePet);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long currentUserId = loginUser.getUser().getId();

        if (AuthorizationHelper.isAdmin(loginUser)) {
            petService.removeById(id);
            return Result.success();
        }

        Pet pet = petService.getById(id);
        if (pet == null) {
            return Result.error("宠物不存在");
        }
        if (!pet.getOwnerId().equals(currentUserId)) {
            return Result.error("无权删除他人宠物");
        }

        petService.removeById(id);
        return Result.success();
    }

    @GetMapping("/search")
    public Result<List<PetVO>> searchByName(@RequestParam String name) {
        if (!StringUtils.hasText(name)) {
            return Result.success(List.of());
        }
        return Result.success(petMapper.selectPetByName(name));
    }

    @GetMapping("/options")
    public Result<List<PetVO>> options() {
        return Result.success(petMapper.selectPetOptions());
    }
}
