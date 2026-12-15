package cn.iocoder.yudao.module.erpext.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 应付单 DO（FR-FI-02）
 *
 * <p>来源单据快照：采购入库（正，暂估）、采购退货（负/红字）、手工调整、采购发票差异调整。
 */
@TableName("erp_ext_ap_bill")
@KeySequence("erp_ext_ap_bill_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtApBillDO extends BaseDO {

    @TableId
    private Long id;

    /** 应付单号 */
    private String billNo;

    /** 供应商编号（erp_supplier.id） */
    private Long supplierId;

    /** 来源类型，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtApBillSourceTypeEnum} */
    private Integer sourceType;

    /** 来源单据编号（手工调整为空） */
    private Long sourceId;

    /** 来源单号（冗余展示） */
    private String sourceNo;

    /** 业务日期（账龄起算日） */
    private LocalDate bizDate;

    /** 应付金额（带符号） */
    private BigDecimal totalAmount;

    /** 已核销金额（带符号） */
    private BigDecimal settledAmount;

    /** 状态，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum} */
    private Integer status;

    /** 备注 */
    private String remark;

}
