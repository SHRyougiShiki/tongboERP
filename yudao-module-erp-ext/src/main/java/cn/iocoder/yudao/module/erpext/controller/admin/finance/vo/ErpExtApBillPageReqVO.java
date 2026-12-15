package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 扩展 - 应付单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ErpExtApBillPageReqVO extends PageParam {

    @Schema(description = "应付单号（模糊）", example = "AP2026")
    private String billNo;

    @Schema(description = "供应商编号", example = "1")
    private Long supplierId;

    @Schema(description = "来源类型：1 采购入库 2 采购退货 3 手工调整 4 采购发票差异调整", example = "1")
    private Integer sourceType;

    @Schema(description = "状态：1 未核销 2 部分核销 3 已结清 4 已作废", example = "1")
    private Integer status;

    @Schema(description = "业务日期起", example = "2026-12-01")
    private LocalDate bizDateStart;

    @Schema(description = "业务日期止", example = "2026-12-31")
    private LocalDate bizDateEnd;

}
