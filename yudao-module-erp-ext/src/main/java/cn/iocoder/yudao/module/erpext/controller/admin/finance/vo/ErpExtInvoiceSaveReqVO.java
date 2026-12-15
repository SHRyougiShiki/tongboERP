package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 扩展 - 发票登记 Request VO")
@Data
public class ErpExtInvoiceSaveReqVO {

    @Schema(description = "发票号码", requiredMode = Schema.RequiredMode.REQUIRED, example = "INV20261215001")
    @NotBlank(message = "发票号码不能为空")
    @Size(max = 64, message = "发票号码长度不能超过 64 个字符")
    private String invoiceNo;

    @Schema(description = "方向：1 销项 2 进项", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "发票方向不能为空")
    private Integer direction;

    @Schema(description = "开票日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2026-12-15")
    @NotNull(message = "开票日期不能为空")
    private LocalDate invoiceDate;

    @Schema(description = "往来单位编号（销项为客户，进项为供应商）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "往来单位不能为空")
    private Long partyId;

    @Schema(description = "价税合计", requiredMode = Schema.RequiredMode.REQUIRED, example = "113.00")
    @NotNull(message = "价税合计不能为空")
    private BigDecimal amount;

    @Schema(description = "税额", requiredMode = Schema.RequiredMode.REQUIRED, example = "13.00")
    @NotNull(message = "税额不能为空")
    private BigDecimal taxAmount;

    @Schema(description = "关联单据类型：0 无 1 销售订单 2 销售出库 3 销售退货 4 采购订单 5 采购入库 6 采购退货 7 收款单 8 付款单", example = "2")
    private Integer linkType;

    @Schema(description = "关联单据编号", example = "10")
    private Long linkId;

    @Schema(description = "备注", example = "已开票")
    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;

}
