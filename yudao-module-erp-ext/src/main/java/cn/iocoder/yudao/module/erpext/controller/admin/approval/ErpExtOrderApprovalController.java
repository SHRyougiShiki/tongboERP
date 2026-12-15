package cn.iocoder.yudao.module.erpext.controller.admin.approval;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.approval.vo.ErpExtApprovalRejectReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.approval.vo.ErpExtApprovalRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.approval.vo.ErpExtApprovalSubmitRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.approval.ErpExtApprovalDO;
import cn.iocoder.yudao.module.erpext.service.approval.ErpExtApprovalService;
import cn.iocoder.yudao.module.erpext.service.approval.ErpExtOrderApprovalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - ERP 扩展 - 订单审批")
@RestController
@RequestMapping("/erp-ext/order-approval")
@Validated
public class ErpExtOrderApprovalController {

    @Resource
    private ErpExtOrderApprovalService orderApprovalService;

    @Resource
    private ErpExtApprovalService approvalService;

    // ========== 销售订单 ==========

    @PostMapping("/sale/submit")
    @Operation(summary = "提交销售订单审批（阈值内自动通过；超阈值生成待审批记录）")
    @Parameter(name = "id", description = "销售订单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:order-approval:submit')")
    public CommonResult<ErpExtApprovalSubmitRespVO> submitSaleOrder(@RequestParam("id") Long id) {
        return success(orderApprovalService.submitSaleOrder(id, getLoginUserId()));
    }

    @PostMapping("/sale/approve")
    @Operation(summary = "销售订单审批通过（禁止提交人自批）")
    @Parameter(name = "id", description = "销售订单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:order-approval:approve')")
    public CommonResult<Boolean> approveSaleOrder(@RequestParam("id") Long id) {
        orderApprovalService.approveSaleOrder(id, getLoginUserId());
        return success(true);
    }

    @PostMapping("/sale/reject")
    @Operation(summary = "驳回销售订单审批")
    @PreAuthorize("@ss.hasPermission('erp-ext:order-approval:approve')")
    public CommonResult<Boolean> rejectSaleOrder(@Validated @RequestBody ErpExtApprovalRejectReqVO reqVO) {
        orderApprovalService.rejectSaleOrder(reqVO.getId(), getLoginUserId(), reqVO.getReason());
        return success(true);
    }

    @PostMapping("/sale/withdraw")
    @Operation(summary = "撤回销售订单审批（仅提交人）")
    @Parameter(name = "id", description = "销售订单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:order-approval:submit')")
    public CommonResult<Boolean> withdrawSaleOrder(@RequestParam("id") Long id) {
        orderApprovalService.withdrawSaleOrder(id, getLoginUserId());
        return success(true);
    }

    // ========== 采购订单 ==========

    @PostMapping("/purchase/submit")
    @Operation(summary = "提交采购订单审批（阈值内自动通过；超阈值生成待审批记录）")
    @Parameter(name = "id", description = "采购订单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:order-approval:submit')")
    public CommonResult<ErpExtApprovalSubmitRespVO> submitPurchaseOrder(@RequestParam("id") Long id) {
        return success(orderApprovalService.submitPurchaseOrder(id, getLoginUserId()));
    }

    @PostMapping("/purchase/approve")
    @Operation(summary = "采购订单审批通过（禁止提交人自批）")
    @Parameter(name = "id", description = "采购订单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:order-approval:approve')")
    public CommonResult<Boolean> approvePurchaseOrder(@RequestParam("id") Long id) {
        orderApprovalService.approvePurchaseOrder(id, getLoginUserId());
        return success(true);
    }

    @PostMapping("/purchase/reject")
    @Operation(summary = "驳回采购订单审批")
    @PreAuthorize("@ss.hasPermission('erp-ext:order-approval:approve')")
    public CommonResult<Boolean> rejectPurchaseOrder(@Validated @RequestBody ErpExtApprovalRejectReqVO reqVO) {
        orderApprovalService.rejectPurchaseOrder(reqVO.getId(), getLoginUserId(), reqVO.getReason());
        return success(true);
    }

    @PostMapping("/purchase/withdraw")
    @Operation(summary = "撤回采购订单审批（仅提交人）")
    @Parameter(name = "id", description = "采购订单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:order-approval:submit')")
    public CommonResult<Boolean> withdrawPurchaseOrder(@RequestParam("id") Long id) {
        orderApprovalService.withdrawPurchaseOrder(id, getLoginUserId());
        return success(true);
    }

    // ========== 审批记录 ==========

    @GetMapping("/list")
    @Operation(summary = "获得单据审批记录列表")
    @Parameter(name = "bizType", description = "业务类型：1 销售订单 2 采购订单", required = true, example = "1")
    @Parameter(name = "bizId", description = "业务单据编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:order-approval:query')")
    public CommonResult<List<ErpExtApprovalRespVO>> getApprovalList(@RequestParam("bizType") Integer bizType,
                                                                    @RequestParam("bizId") Long bizId) {
        List<ErpExtApprovalDO> list = approvalService.getApprovalList(bizType, bizId);
        return success(BeanUtils.toBean(list, ErpExtApprovalRespVO.class));
    }

}
