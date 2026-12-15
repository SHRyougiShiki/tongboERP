package cn.iocoder.yudao.module.erpext.controller.admin.param;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.erpext.controller.admin.param.vo.ErpExtBizParamRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.param.vo.ErpExtBizParamSaveReqVO;
import cn.iocoder.yudao.module.erpext.service.param.ErpExtBizParamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 扩展 - 业务参数")
@RestController
@RequestMapping("/erp-ext/biz-param")
@Validated
public class ErpExtBizParamController {

    @Resource
    private ErpExtBizParamService bizParamService;

    @GetMapping("/list")
    @Operation(summary = "获得业务参数列表（注册表默认值 + 数据库覆盖值合并）")
    @Parameter(name = "group", description = "分组：SD / MM / MFG / INV / FI / MDM", example = "SD")
    @Parameter(name = "key", description = "参数键（模糊）", example = "amount")
    @PreAuthorize("@ss.hasPermission('erp-ext:biz-param:query')")
    public CommonResult<List<ErpExtBizParamRespVO>> getParamList(
            @RequestParam(value = "group", required = false) String group,
            @RequestParam(value = "key", required = false) String key) {
        return success(bizParamService.getParamList(group, key));
    }

    @GetMapping("/get")
    @Operation(summary = "获得单个业务参数（当前生效值）")
    @Parameter(name = "paramKey", description = "参数键", required = true, example = "sd.order.amount.threshold")
    @PreAuthorize("@ss.hasPermission('erp-ext:biz-param:query')")
    public CommonResult<ErpExtBizParamRespVO> getParam(@RequestParam("paramKey") String paramKey) {
        return success(bizParamService.getParam(paramKey));
    }

    @PostMapping("/save")
    @Operation(summary = "保存业务参数覆盖值（按参数键 upsert）")
    @PreAuthorize("@ss.hasPermission('erp-ext:biz-param:save')")
    public CommonResult<Boolean> saveParam(@Valid @RequestBody ErpExtBizParamSaveReqVO reqVO) {
        bizParamService.saveParamValue(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除业务参数覆盖值（恢复默认值）")
    @Parameter(name = "paramKey", description = "参数键", required = true, example = "sd.order.amount.threshold")
    @PreAuthorize("@ss.hasPermission('erp-ext:biz-param:delete')")
    public CommonResult<Boolean> deleteParam(@RequestParam("paramKey") String paramKey) {
        bizParamService.deleteParamValue(paramKey);
        return success(true);
    }

}
