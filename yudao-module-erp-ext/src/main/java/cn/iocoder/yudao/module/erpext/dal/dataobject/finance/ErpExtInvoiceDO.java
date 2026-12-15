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
 * 发票登记 DO（FR-FI-03）
 *
 * <p>销项/进项发票登记与关联单据；登记后不可修改（只增）。
 */
@TableName("erp_ext_invoice")
@KeySequence("erp_ext_invoice_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtInvoiceDO extends BaseDO {

    @TableId
    private Long id;

    /** 发票号码（同方向唯一） */
    private String invoiceNo;

    /** 方向，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtInvoiceDirectionEnum} */
    private Integer direction;

    /** 开票日期 */
    private LocalDate invoiceDate;

    /** 往来单位编号：销项为客户，进项为供应商 */
    private Long partyId;

    /** 价税合计 */
    private BigDecimal amount;

    /** 税额 */
    private BigDecimal taxAmount;

    /** 关联单据类型，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtInvoiceLinkTypeEnum} */
    private Integer linkType;

    /** 关联单据编号 */
    private Long linkId;

    /** 备注 */
    private String remark;

}
