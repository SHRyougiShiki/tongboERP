package cn.iocoder.yudao.module.erpext.controller.admin.bom;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomCopyReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomExpandReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomExpandRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomImportExcelVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomWhereUsedRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.common.vo.ErpExtImportRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomDO;
import cn.iocoder.yudao.module.erpext.service.bom.ErpExtBomExpandService;
import cn.iocoder.yudao.module.erpext.service.bom.ErpExtBomImportService;
import cn.iocoder.yudao.module.erpext.service.bom.ErpExtBomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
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
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.MAX_IMPORT_ROWS;

@Tag(name = "管理后台 - ERP 扩展 - BOM")
@RestController
@RequestMapping("/erp-ext/bom")
@Validated
public class ErpExtBomController {

    @Resource
    private ErpExtBomService bomService;

    @Resource
    private ErpExtBomExpandService bomExpandService;

    @Resource
    private ErpExtBomImportService bomImportService;

    @GetMapping("/page")
    @Operation(summary = "获得 BOM 分页")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:query')")
    public CommonResult<PageResult<ErpExtBomRespVO>> getBomPage(@Valid ErpExtBomPageReqVO pageReqVO) {
        PageResult<ErpExtBomDO> pageResult = bomService.getBomPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpExtBomRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得 BOM（头 + 明细）")
    @Parameter(name = "id", description = "BOM 编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:query')")
    public CommonResult<ErpExtBomRespVO> getBom(@RequestParam("id") Long id) {
        ErpExtBomDO bom = bomService.getBom(id);
        if (bom == null) {
            return success(null);
        }
        ErpExtBomRespVO resp = BeanUtils.toBean(bom, ErpExtBomRespVO.class);
        resp.setLines(BeanUtils.toBean(bomService.getBomLines(id), ErpExtBomRespVO.Line.class));
        return success(resp);
    }

    @PostMapping("/save")
    @Operation(summary = "保存 BOM 草稿（头 + 明细整单保存）")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:save')")
    public CommonResult<Long> saveBom(@Valid @RequestBody ErpExtBomSaveReqVO reqVO) {
        return success(bomService.saveBom(reqVO));
    }

    @PostMapping("/copy")
    @Operation(summary = "复制 BOM 为新版本草稿")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:save')")
    public CommonResult<Long> copyBom(@Valid @RequestBody ErpExtBomCopyReqVO reqVO) {
        return success(bomService.copyBom(reqVO));
    }

    @PostMapping("/activate")
    @Operation(summary = "生效 BOM（草稿 → 已生效）")
    @Parameter(name = "id", description = "BOM 编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:update')")
    public CommonResult<Boolean> activateBom(@RequestParam("id") Long id) {
        bomService.activateBom(id);
        return success(true);
    }

    @PostMapping("/disable")
    @Operation(summary = "停用 BOM（已生效 → 已停用）")
    @Parameter(name = "id", description = "BOM 编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:update')")
    public CommonResult<Boolean> disableBom(@RequestParam("id") Long id) {
        bomService.disableBom(id);
        return success(true);
    }

    @PostMapping("/set-default")
    @Operation(summary = "设为产品默认 BOM 版本")
    @Parameter(name = "id", description = "BOM 编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:update')")
    public CommonResult<Boolean> setDefaultBom(@RequestParam("id") Long id) {
        bomService.setDefaultBom(id);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除 BOM 草稿")
    @Parameter(name = "id", description = "BOM 编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:delete')")
    public CommonResult<Boolean> deleteBom(@RequestParam("id") Long id) {
        bomService.deleteBom(id);
        return success(true);
    }

    @GetMapping("/where-used")
    @Operation(summary = "BOM 反查（用在何处）")
    @Parameter(name = "componentProductId", description = "子件产品编号", required = true, example = "2001")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:query')")
    public CommonResult<List<ErpExtBomWhereUsedRespVO>> getWhereUsed(@RequestParam("componentProductId") Long componentProductId) {
        return success(bomService.getWhereUsed(componentProductId));
    }

    @GetMapping("/expand")
    @Operation(summary = "BOM 多级展开（多级树、累计用量）")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:query')")
    public CommonResult<ErpExtBomExpandRespVO> expand(@Valid ErpExtBomExpandReqVO reqVO) {
        return success(bomExpandService.expand(reqVO));
    }

    @GetMapping("/get-import-template")
    @Operation(summary = "获得 BOM 导入模板（扁平多行，按 产品条码+版本号 分组）")
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:import')")
    public void importTemplate(HttpServletResponse response) throws IOException {
        List<ErpExtBomImportExcelVO> list = Arrays.asList(
                ErpExtBomImportExcelVO.builder().barCode("SP001").version("V1.0")
                        .effectiveDate("2026-01-01").bomRemark("示例BOM")
                        .componentBarCode("SP002").quantity("2").lossRate("0").supplyType("自制")
                        .processNo("10").build(),
                ErpExtBomImportExcelVO.builder().barCode("SP001").version("V1.0")
                        .componentBarCode("SP003").quantity("1").lossRate("5").supplyType("采购").build());
        ExcelUtils.write(response, "BOM导入模板.xls", "数据", ErpExtBomImportExcelVO.class, list);
    }

    @PostMapping("/import")
    @Operation(summary = "导入 BOM（生成草稿）")
    @Parameters({
            @Parameter(name = "file", description = "Excel 文件", required = true)
    })
    @PreAuthorize("@ss.hasPermission('erp-ext:bom:import')")
    public CommonResult<ErpExtImportRespVO> importExcel(@RequestParam("file") MultipartFile file) throws Exception {
        List<ErpExtBomImportExcelVO> list = ExcelUtils.read(file, ErpExtBomImportExcelVO.class, MAX_IMPORT_ROWS + 1);
        return success(bomImportService.importBom(list));
    }

}
