package cn.iocoder.yudao.module.erpext.controller.admin.approval;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erpext.service.approval.ErpExtSaleOutApprovalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - ERP 扩展 - 销售出库审核")
@RestController
@RequestMapping("/erp-ext/sale-out")
@Validated
public class ErpExtSaleOutApprovalController {

    @Resource
    private ErpExtSaleOutApprovalService saleOutApprovalService;

    @PostMapping("/approve")
    @Operation(summary = "审核销售出库单（核销销售订单占用 + 上游扣减现存量）")
    @Parameter(name = "id", description = "销售出库单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:sale-out:approve')")
    public CommonResult<Boolean> approve(@RequestParam("id") Long id) {
        saleOutApprovalService.approveSaleOut(id, getLoginUserId());
        return success(true);
    }

    @PostMapping("/unapprove")
    @Operation(summary = "反审核销售出库单（上游恢复现存量 + 重新占用销售订单库存）")
    @Parameter(name = "id", description = "销售出库单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:sale-out:approve')")
    public CommonResult<Boolean> unapprove(@RequestParam("id") Long id) {
        saleOutApprovalService.unapproveSaleOut(id, getLoginUserId());
        return success(true);
    }

}
