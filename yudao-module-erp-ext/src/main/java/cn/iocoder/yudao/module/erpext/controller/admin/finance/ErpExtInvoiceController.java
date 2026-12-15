package cn.iocoder.yudao.module.erpext.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtInvoicePageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtInvoiceRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtInvoiceSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;
import cn.iocoder.yudao.module.erpext.service.finance.ErpExtInvoiceService;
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

import java.math.BigDecimal;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 扩展 - 发票登记")
@RestController
@RequestMapping("/erp-ext/invoice")
@Validated
public class ErpExtInvoiceController {

    @Resource
    private ErpExtInvoiceService invoiceService;

    @PostMapping("/save")
    @Operation(summary = "登记发票（同方向发票号唯一；不可修改/作废）")
    @PreAuthorize("@ss.hasPermission('erp-ext:invoice:save')")
    public CommonResult<Long> saveInvoice(@Validated @RequestBody ErpExtInvoiceSaveReqVO reqVO) {
        return success(invoiceService.createInvoice(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得发票")
    @Parameter(name = "id", description = "发票编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:invoice:query')")
    public CommonResult<ErpExtInvoiceRespVO> getInvoice(@RequestParam("id") Long id) {
        return success(toResp(invoiceService.getInvoice(id)));
    }

    @GetMapping("/page")
    @Operation(summary = "获得发票分页")
    @PreAuthorize("@ss.hasPermission('erp-ext:invoice:query')")
    public CommonResult<PageResult<ErpExtInvoiceRespVO>> getInvoicePage(@Validated ErpExtInvoicePageReqVO reqVO) {
        PageResult<ErpExtInvoiceDO> page = invoiceService.getInvoicePage(reqVO);
        PageResult<ErpExtInvoiceRespVO> result = BeanUtils.toBean(page, ErpExtInvoiceRespVO.class);
        result.getList().forEach(vo -> vo.setNetAmount(netAmount(vo)));
        return success(result);
    }

    private static ErpExtInvoiceRespVO toResp(ErpExtInvoiceDO invoice) {
        ErpExtInvoiceRespVO vo = BeanUtils.toBean(invoice, ErpExtInvoiceRespVO.class);
        vo.setNetAmount(netAmount(vo));
        return vo;
    }

    private static BigDecimal netAmount(ErpExtInvoiceRespVO vo) {
        BigDecimal amount = vo.getAmount() == null ? BigDecimal.ZERO : vo.getAmount();
        BigDecimal tax = vo.getTaxAmount() == null ? BigDecimal.ZERO : vo.getTaxAmount();
        return amount.subtract(tax);
    }

}
