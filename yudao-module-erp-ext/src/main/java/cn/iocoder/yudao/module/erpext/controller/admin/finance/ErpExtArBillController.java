package cn.iocoder.yudao.module.erpext.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAgingRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillManualReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.service.finance.ErpExtArBillService;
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
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.AR_BILL_SOURCE_TYPE_INVALID;

@Tag(name = "管理后台 - ERP 扩展 - 应收单")
@RestController
@RequestMapping("/erp-ext/ar-bill")
@Validated
public class ErpExtArBillController {

    @Resource
    private ErpExtArBillService arBillService;

    @GetMapping("/get")
    @Operation(summary = "获得应收单")
    @Parameter(name = "id", description = "应收单编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:ar-bill:query')")
    public CommonResult<ErpExtArBillRespVO> getBill(@RequestParam("id") Long id) {
        return success(toResp(arBillService.getBill(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "获得应收单分页")
    @PreAuthorize("@ss.hasPermission('erp-ext:ar-bill:query')")
    public CommonResult<PageResult<ErpExtArBillRespVO>> getBillPage(@Validated ErpExtArBillPageReqVO reqVO) {
        PageResult<ErpExtArBillDO> page = arBillService.getBillPage(reqVO);
        PageResult<ErpExtArBillRespVO> result = BeanUtils.toBean(page, ErpExtArBillRespVO.class);
        result.getList().forEach(vo -> vo.setRemainingAmount(remaining(vo)));
        return success(result);
    }

    @PostMapping("/manual")
    @Operation(summary = "手工调整应收单")
    @PreAuthorize("@ss.hasPermission('erp-ext:ar-bill:manual')")
    public CommonResult<Long> manualCreate(@Validated @RequestBody ErpExtArBillManualReqVO reqVO) {
        return success(arBillService.manualCreate(reqVO));
    }

    @PostMapping("/generate")
    @Operation(summary = "由已审核销售出库/销售退货生成应收单（幂等）")
    @Parameter(name = "sourceType", description = "来源类型：1 销售出库 2 销售退货", required = true)
    @Parameter(name = "sourceId", description = "来源单据编号", required = true)
    @PreAuthorize("@ss.hasPermission('erp-ext:ar-bill:generate')")
    public CommonResult<Long> generate(@RequestParam("sourceType") Integer sourceType,
                                       @RequestParam("sourceId") Long sourceId) {
        if (sourceType == null) {
            throw exception(AR_BILL_SOURCE_TYPE_INVALID);
        }
        if (sourceType == 1) {
            return success(arBillService.generateFromSaleOut(sourceId));
        }
        if (sourceType == 2) {
            return success(arBillService.generateFromSaleReturn(sourceId));
        }
        throw exception(AR_BILL_SOURCE_TYPE_INVALID);
    }

    @GetMapping("/aging")
    @Operation(summary = "应收账龄分析（按客户分组，30/60/90/180 天分桶）")
    @Parameter(name = "asOfDate", description = "截止日期（默认今天）", example = "2026-12-15")
    @Parameter(name = "customerId", description = "客户编号（可空）")
    @PreAuthorize("@ss.hasPermission('erp-ext:ar-bill:query')")
    public CommonResult<ErpExtAgingRespVO> getAging(
            @RequestParam(value = "asOfDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate asOfDate,
            @RequestParam(value = "customerId", required = false) Long customerId) {
        return success(arBillService.getAging(asOfDate, customerId));
    }

    private static ErpExtArBillRespVO toResp(ErpExtArBillDO bill) {
        ErpExtArBillRespVO vo = BeanUtils.toBean(bill, ErpExtArBillRespVO.class);
        vo.setRemainingAmount(remaining(vo));
        return vo;
    }

    private static BigDecimal remaining(ErpExtArBillRespVO vo) {
        BigDecimal total = vo.getTotalAmount() == null ? BigDecimal.ZERO : vo.getTotalAmount();
        BigDecimal settled = vo.getSettledAmount() == null ? BigDecimal.ZERO : vo.getSettledAmount();
        return total.subtract(settled);
    }

}
