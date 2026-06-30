package com.petclinic.modules.config.security;

import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.entity.Appointment;
import com.petclinic.modules.entity.Pet;

public final class AuthorizationHelper {

    private AuthorizationHelper() {
    }

    public static boolean hasRole(LoginUser user, String role) {
        String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return user.getAuthorities().stream()
                .anyMatch(a -> authority.equals(a.getAuthority()));
    }

    public static boolean isAdmin(LoginUser user) {
        return hasRole(user, "ADMIN");
    }

    public static boolean isDoctor(LoginUser user) {
        return hasRole(user, "DOCTOR");
    }

    public static boolean isNurse(LoginUser user) {
        return hasRole(user, "NURSE");
    }

    public static boolean isOwner(LoginUser user) {
        return hasRole(user, "OWNER");
    }

    public static void assertCanPay(Appointment appointment, LoginUser user) {
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (isAdmin(user)) {
            return;
        }
        if (isOwner(user) && appointment.getOwnerId().equals(user.getUserId())) {
            return;
        }
        throw new BusinessException("无权支付该预约");
    }

    public static void assertCanCancel(Appointment appointment, LoginUser user) {
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (isAdmin(user) || isNurse(user)) {
            return;
        }
        if (isOwner(user) && appointment.getOwnerId().equals(user.getUserId())) {
            return;
        }
        if (isDoctor(user) && appointment.getDoctorId().equals(user.getUserId())) {
            return;
        }
        throw new BusinessException("无权取消该预约");
    }

    public static void assertCanComplete(Appointment appointment, LoginUser user) {
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (isAdmin(user)) {
            return;
        }
        if (isDoctor(user) && appointment.getDoctorId().equals(user.getUserId())) {
            return;
        }
        throw new BusinessException("无权完成该预约");
    }

    public static void assertCanAccessAppointment(Appointment appointment, LoginUser user) {
        if (appointment == null) {
            throw new BusinessException("预约不存在");
        }
        if (isAdmin(user) || isNurse(user)) {
            return;
        }
        if (isDoctor(user) && appointment.getDoctorId().equals(user.getUserId())) {
            return;
        }
        if (isOwner(user) && appointment.getOwnerId().equals(user.getUserId())) {
            return;
        }
        throw new BusinessException("无权访问该预约");
    }

    public static void assertPetReadable(Pet pet, LoginUser user) {
        if (pet == null) {
            throw new BusinessException("宠物不存在");
        }
        if (isAdmin(user) || isDoctor(user) || isNurse(user)) {
            return;
        }
        if (isOwner(user) && pet.getOwnerId().equals(user.getUserId())) {
            return;
        }
        throw new BusinessException("无权查看该宠物信息");
    }
}
