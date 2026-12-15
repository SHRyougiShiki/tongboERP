package cn.iocoder.yudao.module.erpext.service.bom;

import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomImportExcelVO;
import cn.iocoder.yudao.module.erpext.controller.admin.common.vo.ErpExtImportRespVO;

import java.util.List;

/**
 * BOM Excel 导入 Service
 *
 * <p>扁平多行：每行一条明细，按 (产品条码, 版本号) 分组为一个 BOM 草稿。
 * 整批事务：先只读预校验并返回逐行错误，任一错误都不写入；全部通过才在同一事务内保存。
 */
public interface ErpExtBomImportService {

    /**
     * 导入 BOM（生成草稿）
     *
     * @param list Excel 行数据
     * @return 导入结果（createCount 为创建的 BOM 份数）
     */
    ErpExtImportRespVO importBom(List<ErpExtBomImportExcelVO> list);

}
