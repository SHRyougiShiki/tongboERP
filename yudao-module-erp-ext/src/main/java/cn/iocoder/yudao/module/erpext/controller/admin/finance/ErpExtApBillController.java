package cn.iocoder.yudao.module.erpext.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAgingRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillManualReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.service.finance.ErpExtApBillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AP_BILL_SOURCE_TYPE_INVALID;

@Tag(name = "管理后台 - ERP 扩展 - 应付单")
@RestController
@RequestMapping("/erp-ext/ap-bill")
@Validated
public class ErpExtApBillController {

    @Resource
    private ErpExtApBillService apBillService;

    @GetMapping("/get")
    @Operation(summary = "获得应付单")
    @Parameter(name = "id", description = "应付单编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:ap-bill:query')")
    public CommonResult<ErpExtApBillRespVO> getBill(@RequestParam("id") Long id) {
        return success(toResp(apBillService.getBill(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "获得应付单分页")
    @PreAuthorize("@ss.hasPermission('erp-ext:ap-bill:query')")
    public CommonResult<PageResult<ErpExtApBillRespVO>> getBillPage(@Validated ErpExtApBillPageReqVO reqVO) {
        PageResult<ErpExtApBillDO> page = apBillService.getBillPage(reqVO);
        PageResult<ErpExtApBillRespVO> result = BeanUtils.toBean(page, ErpExtApBillRespVO.class);
        result.getList().forEach(vo -> vo.setRemainingAmount(remaining(vo)));
        return success(result);
    }

    @PostMapping("/manual")
    @Operation(summary = "手工调整应付单")
    @PreAuthorize("@ss.hasPermission('erp-ext:ap-bill:manual')")
    public CommonResult<Long> manualCreate(@Validated @RequestBody ErpExtApBillManualReqVO reqVO) {
        return success(apBillService.manualCreate(reqVO));
    }

    @PostMapping("/generate")
    @Operation(summary = "由已审核采购入库/采购退货生成应付单（幂等）")
    @Parameter(name = "sourceType", description = "来源类型：1 采购入库 2 采购退货", required = true)
    @Parameter(name = "sourceId", description = "来源单据编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp-ext:ap-bill:generate')")
    public CommonResult<Long> generate(@RequestParam("sourceType") Integer sourceType,
                                       @RequestParam("sourceId") Long sourceId) {
        if (sourceType == null) {
            throw exception(AP_BILL_SOURCE_TYPE_INVALID);
        }
        if (sourceType == 1) {
            return success(apBillService.generateFromPurchaseIn(sourceId));
        }
        if (sourceType == 2) {
            return success(apBillService.generateFromPurchaseReturn(sourceId));
        }
        throw exception(AP_BILL_SOURCE_TYPE_INVALID);
    }

    @GetMapping("/aging")
    @Operation(summary = "应付账龄分析（按供应商分组，30/60/90/180 天分桶）")
    @Parameter(name = "asOfDate", description = "截止日期（默认今天）", example = "2026-12-15")
    @Parameter(name = "supplierId", description = "供应商编号（可空）")
    @PreAuthorize("@ss.hasPermission('erp-ext:ap-bill:query')")
    public CommonResult<ErpExtAgingRespVO> getAging(
            @RequestParam(value = "asOfDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(value = "supplierId", required = false) Long supplierId) {
        return success(apBillService.getAging(asOfDate, supplierId));
    }

    private static ErpExtApBillRespVO toResp(ErpExtApBillDO bill) {
        ErpExtApBillRespVO vo = BeanUtils.toBean(bill, ErpExtApBillRespVO.class);
        vo.setRemainingAmount(remaining(vo));
        return vo;
    }

    private static BigDecimal remaining(ErpExtApBillRespVO vo) {
        BigDecimal total = vo.getTotalAmount() == null ? BigDecimal.ZERO : vo.getTotalAmount();
        BigDecimal settled = vo.getSettledAmount() == null ? BigDecimal.ZERO : vo.getSettledAmount();
        return total.subtract(settled);
    }

}
