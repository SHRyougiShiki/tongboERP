package cn.iocoder.yudao.module.erpext.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.receipt.ErpFinanceReceiptSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAdvanceReceiptSaveReqVO;
import cn.iocoder.yudao.module.erpext.service.finance.ErpExtFinanceSettlementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - ERP 扩展 - 收款单")
@RestController
@RequestMapping("/erp-ext/finance-receipt")
@Validated
public class ErpExtFinanceReceiptController {

    @Resource
    private ErpExtFinanceSettlementService financeSettlementService;

    @PostMapping("/create")
    @Operation(summary = "创建收款单（先修复来源单据可空金额，再委托上游创建）")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-receipt:save')")
    public CommonResult<Long> create(@Validated @RequestBody ErpFinanceReceiptSaveReqVO reqVO) {
        return success(financeSettlementService.createReceipt(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新收款单（仅未审核可改，先修复来源单据可空金额）")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-receipt:save')")
    public CommonResult<Boolean> update(@Validated @RequestBody ErpFinanceReceiptSaveReqVO reqVO) {
        financeSettlementService.updateReceipt(reqVO);
        return success(true);
    }

    @PostMapping("/create-advance")
    @Operation(summary = "创建预收款单（无关联来源单据，审核后可用于手工核销应收）")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-receipt:save')")
    public CommonResult<Long> createAdvance(@Validated @RequestBody ErpExtAdvanceReceiptSaveReqVO reqVO) {
        return success(financeSettlementService.createAdvanceReceipt(reqVO));
    }

    @PostMapping("/approve")
    @Operation(summary = "审核收款单（禁止自审；按明细/预收余额自动核销应收单）")
    @Parameter(name = "id", description = "收款单编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-receipt:approve')")
    public CommonResult<Boolean> approve(@RequestParam("id") Long id) {
        financeSettlementService.approveReceipt(id, getLoginUserId());
        return success(true);
    }

    @PostMapping("/unapprove")
    @Operation(summary = "反审核收款单（冲销本单全部有效核销并回减应收单已核销金额）")
    @Parameter(name = "id", description = "收款单编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-receipt:approve')")
    public CommonResult<Boolean> unapprove(@RequestParam("id") Long id) {
        financeSettlementService.unapproveReceipt(id, getLoginUserId());
        return success(true);
    }

}
