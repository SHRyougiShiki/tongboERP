package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 扩展 - 应付单 Response VO")
@Data
public class ErpExtApBillRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "应付单号", example = "AP20261215000001")
    private String billNo;

    @Schema(description = "供应商编号", example = "1")
    private Long supplierId;

    @Schema(description = "来源类型：1 采购入库 2 采购退货 3 手工调整 4 采购发票差异调整", example = "1")
    private Integer sourceType;

    @Schema(description = "来源单据编号", example = "100")
    private Long sourceId;

    @Schema(description = "来源单号", example = "CGRK20261215000001")
    private String sourceNo;

    @Schema(description = "业务日期")
    private LocalDate bizDate;

    @Schema(description = "应付金额（带符号）")
    private BigDecimal totalAmount;

    @Schema(description = "已核销金额（带符号）")
    private BigDecimal settledAmount;

    @Schema(description = "未核销余额 = totalAmount - settledAmount")
    private BigDecimal remainingAmount;

    @Schema(description = "状态：1 未核销 2 部分核销 3 已结清 4 已作废", example = "1")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
