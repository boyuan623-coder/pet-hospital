package com.petclinic.modules.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petclinic.common.exception.BusinessException;
import com.petclinic.modules.config.common.InvoiceStatus;
import com.petclinic.modules.config.common.PrescriptionStatus;
import com.petclinic.modules.dto.InvoicePayDTO;
import com.petclinic.modules.entity.Appointment;
import com.petclinic.modules.entity.Invoice;
import com.petclinic.modules.entity.MedicalRecord;
import com.petclinic.modules.entity.Pet;
import com.petclinic.modules.entity.Prescription;
import com.petclinic.modules.entity.SysUser;
import com.petclinic.modules.mapper.InvoiceMapper;
import com.petclinic.modules.mapper.PrescriptionItemMapper;
import com.petclinic.modules.service.IAppointmentService;
import com.petclinic.modules.service.IInvoiceService;
import com.petclinic.modules.service.IMedicalRecordService;
import com.petclinic.modules.service.IPetService;
import com.petclinic.modules.service.IPrescriptionService;
import com.petclinic.modules.service.ISysUserService;
import com.petclinic.modules.vo.InvoiceDetailVO;
import com.petclinic.modules.vo.InvoicePageVO;
import com.petclinic.modules.vo.PageResult;
import com.petclinic.modules.vo.PrescriptionItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl
        extends ServiceImpl<InvoiceMapper, Invoice>
        implements IInvoiceService {

    private final IPrescriptionService prescriptionService;
    private final IMedicalRecordService medicalRecordService;
    private final IAppointmentService appointmentService;
    private final IPetService petService;
    private final ISysUserService sysUserService;
    private final PrescriptionItemMapper prescriptionItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Invoice createFromPrescription(Long prescriptionId) {
        Prescription prescription = prescriptionService.getById(prescriptionId);
        if (prescription == null) {
            throw new BusinessException("处方不存在");
        }
        if (prescription.getStatus() != PrescriptionStatus.DISPENSED) {
            throw new BusinessException("仅已发药处方可开账单");
        }

        Long existing = lambdaQuery()
                .eq(Invoice::getPrescriptionId, prescriptionId)
                .in(Invoice::getStatus, InvoiceStatus.UNPAID, InvoiceStatus.PAID)
                .count();
        if (existing > 0) {
            throw new BusinessException("该处方已存在账单");
        }

        MedicalRecord record = medicalRecordService.getById(prescription.getMedicalRecordId());
        if (record == null) {
            throw new BusinessException("关联病历不存在");
        }

        Long ownerId = resolveOwnerId(record);
        if (ownerId == null) {
            throw new BusinessException("无法确定宠物主人");
        }

        Invoice invoice = new Invoice();
        invoice.setInvoiceNo(generateInvoiceNo());
        invoice.setPrescriptionId(prescriptionId);
        invoice.setOwnerId(ownerId);
        invoice.setPetId(record.getPetId());
        invoice.setTotalAmount(prescription.getTotalAmount());
        invoice.setStatus(InvoiceStatus.UNPAID);
        invoice.setCreatedAt(LocalDateTime.now());
        save(invoice);
        return invoice;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long invoiceId, InvoicePayDTO dto, Long operatorId) {
        Invoice invoice = getById(invoiceId);
        if (invoice == null) {
            throw new BusinessException("账单不存在");
        }
        if (invoice.getStatus() != InvoiceStatus.UNPAID) {
            throw new BusinessException("账单状态不可支付");
        }
        if (dto == null || !StringUtils.hasText(dto.getPayMethod())) {
            throw new BusinessException("请选择支付方式");
        }

        invoice.setPayMethod(dto.getPayMethod());
        invoice.setPayTime(LocalDateTime.now());
        invoice.setOperatorId(operatorId);
        invoice.setStatus(InvoiceStatus.PAID);
        updateById(invoice);

        Prescription prescription = prescriptionService.getById(invoice.getPrescriptionId());
        if (prescription != null && prescription.getStatus() == PrescriptionStatus.DISPENSED) {
            prescription.setStatus(PrescriptionStatus.PAID);
            prescriptionService.updateById(prescription);
        }
    }

    @Override
    public PageResult<InvoicePageVO> page(String status, Integer pageNum, Integer pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<InvoicePageVO> records = baseMapper.selectPage(status, offset, pageSize);
        Long total = baseMapper.selectPageCount(status);
        return new PageResult<>(records, total);
    }

    @Override
    public InvoiceDetailVO getDetail(Long invoiceId) {
        Invoice invoice = getById(invoiceId);
        if (invoice == null) {
            throw new BusinessException("账单不存在");
        }

        Prescription prescription = prescriptionService.getById(invoice.getPrescriptionId());
        MedicalRecord record = prescription == null
                ? null
                : medicalRecordService.getById(prescription.getMedicalRecordId());

        InvoiceDetailVO vo = new InvoiceDetailVO();
        vo.setInvoice(invoice);
        if (record != null) {
            vo.setDoctorName(resolveDoctorName(record));
        }
        vo.setPetName(resolvePetName(invoice.getPetId()));
        vo.setOwnerName(resolveOwnerName(invoice.getOwnerId()));
        vo.setItems(prescriptionItemMapper.selectByPrescriptionId(invoice.getPrescriptionId()));
        return vo;
    }

    private Long resolveOwnerId(MedicalRecord record) {
        if (record.getAppointmentId() != null) {
            Appointment appointment = appointmentService.getById(record.getAppointmentId());
            if (appointment != null && appointment.getOwnerId() != null) {
                return appointment.getOwnerId();
            }
        }
        if (record.getPetId() != null) {
            Pet pet = petService.getById(record.getPetId());
            if (pet != null && pet.getOwnerId() != null) {
                return pet.getOwnerId();
            }
        }
        return null;
    }

    private String generateInvoiceNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "INV" + time + random;
    }

    private String resolvePetName(Long petId) {
        if (petId == null) {
            return null;
        }
        Pet pet = petService.getById(petId);
        return pet == null ? null : pet.getName();
    }

    private String resolveOwnerName(Long ownerId) {
        if (ownerId == null) {
            return null;
        }
        SysUser user = sysUserService.getById(ownerId);
        return user == null ? null : user.getRealName();
    }

    private String resolveDoctorName(MedicalRecord record) {
        if (record.getDoctorId() == null) {
            return null;
        }
        SysUser user = sysUserService.getById(record.getDoctorId());
        return user == null ? null : user.getRealName();
    }
}

