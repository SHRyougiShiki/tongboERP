package cn.iocoder.yudao.module.erpext.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtWriteoffApplyReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtWriteoffRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtWriteoffItemDO;
import cn.iocoder.yudao.module.erpext.service.finance.ErpExtWriteoffService;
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

@Tag(name = "管理后台 - ERP 扩展 - 收付款核销")
@RestController
@RequestMapping("/erp-ext/writeoff")
@Validated
public class ErpExtWriteoffController {

    @Resource
    private ErpExtWriteoffService writeoffService;

    @PostMapping("/apply")
    @Operation(summary = "手工核销（已审核收/付款单核销未结清应收/应付单）")
    @PreAuthorize("@ss.hasPermission('erp-ext:writeoff:apply')")
    public CommonResult<Long> apply(@Validated @RequestBody ErpExtWriteoffApplyReqVO reqVO) {
        return success(writeoffService.applyManual(reqVO));
    }

    @GetMapping("/list")
    @Operation(summary = "查询核销记录")
    @Parameter(name = "receiptType", description = "收付款单类型：1 收款单 2 付款单")
    @Parameter(name = "receiptId", description = "收付款单编号")
    @Parameter(name = "billType", description = "应收/应付单类型：1 应收 2 应付")
    @Parameter(name = "billId", description = "应收/应付单编号")
    @PreAuthorize("@ss.hasPermission('erp-ext:writeoff:query')")
    public CommonResult<List<ErpExtWriteoffRespVO>> getList(
            @RequestParam(value = "receiptType", required = false) Integer receiptType,
            @RequestParam(value = "receiptId", required = false) Long receiptId,
            @RequestParam(value = "billType", required = false) Integer billType,
            @RequestParam(value = "billId", required = false) Long billId) {
        List<ErpExtWriteoffItemDO> list = writeoffService.getWriteoffList(receiptType, receiptId, billType, billId);
        return success(BeanUtils.toBean(list, ErpExtWriteoffRespVO.class));
    }

}
