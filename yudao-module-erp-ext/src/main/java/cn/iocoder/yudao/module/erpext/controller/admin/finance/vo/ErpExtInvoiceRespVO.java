package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 扩展 - 发票登记 Response VO")
@Data
public class ErpExtInvoiceRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "发票号码")
    private String invoiceNo;

    @Schema(description = "方向：1 销项 2 进项")
    private Integer direction;

    @Schema(description = "开票日期")
    private LocalDate invoiceDate;

    @Schema(description = "往来单位编号")
    private Long partyId;

    @Schema(description = "价税合计")
    private BigDecimal amount;

    @Schema(description = "税额")
    private BigDecimal taxAmount;

    @Schema(description = "不含税金额 = amount - taxAmount")
    private BigDecimal netAmount;

    @Schema(description = "关联单据类型")
    private Integer linkType;

    @Schema(description = "关联单据编号")
    private Long linkId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
