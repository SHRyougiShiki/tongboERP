package cn.iocoder.yudao.module.erpext.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erp.controller.admin.finance.vo.payment.ErpFinancePaymentSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAdvancePaymentSaveReqVO;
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

@Tag(name = "管理后台 - ERP 扩展 - 付款单")
@RestController
@RequestMapping("/erp-ext/finance-payment")
@Validated
public class ErpExtFinancePaymentController {

    @Resource
    private ErpExtFinanceSettlementService financeSettlementService;

    @PostMapping("/create")
    @Operation(summary = "创建付款单（先修复来源单据可空金额，再委托上游创建）")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-payment:save')")
    public CommonResult<Long> create(@Validated @RequestBody ErpFinancePaymentSaveReqVO reqVO) {
        return success(financeSettlementService.createPayment(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新付款单（仅未审核可改，先修复来源单据可空金额）")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-payment:save')")
    public CommonResult<Boolean> update(@Validated @RequestBody ErpFinancePaymentSaveReqVO reqVO) {
        financeSettlementService.updatePayment(reqVO);
        return success(true);
    }

    @PostMapping("/create-advance")
    @Operation(summary = "创建预付款单（无关联来源单据，审核后可用于手工核销应付）")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-payment:save')")
    public CommonResult<Long> createAdvance(@Validated @RequestBody ErpExtAdvancePaymentSaveReqVO reqVO) {
        return success(financeSettlementService.createAdvancePayment(reqVO));
    }

    @PostMapping("/approve")
    @Operation(summary = "审核付款单（禁止自审；按明细/预付余额自动核销应付单）")
    @Parameter(name = "id", description = "付款单编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-payment:approve')")
    public CommonResult<Boolean> approve(@RequestParam("id") Long id) {
        financeSettlementService.approvePayment(id, getLoginUserId());
        return success(true);
    }

    @PostMapping("/unapprove")
    @Operation(summary = "反审核付款单（冲销本单全部有效核销并回减应付单已核销金额）")
    @Parameter(name = "id", description = "付款单编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:finance-payment:approve')")
    public CommonResult<Boolean> unapprove(@RequestParam("id") Long id) {
        financeSettlementService.unapprovePayment(id, getLoginUserId());
        return success(true);
    }

}
