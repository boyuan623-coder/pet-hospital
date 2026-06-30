package com.petclinic.modules.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petclinic.modules.entity.Invoice;
import com.petclinic.modules.vo.InvoicePageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface InvoiceMapper extends BaseMapper<Invoice> {

    List<InvoicePageVO> selectPage(
            @Param("status") String status,
            @Param("offset") Integer offset,
            @Param("pageSize") Integer pageSize
    );

    Long selectPageCount(@Param("status") String status);
}
