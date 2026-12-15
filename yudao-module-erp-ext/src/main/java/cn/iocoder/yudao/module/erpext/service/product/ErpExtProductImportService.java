package cn.iocoder.yudao.module.erpext.service.product;

import cn.iocoder.yudao.module.erpext.controller.admin.common.vo.ErpExtImportRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductImportExcelVO;

import java.util.List;

/**
 * 物料扩展 Excel 导入 Service
 *
 * <p>整批事务：先只读预校验并返回逐行错误，任一错误都不写入；全部通过才在同一事务内保存。
 */
public interface ErpExtProductImportService {

    /**
     * 导入物料扩展
     *
     * @param list          Excel 行数据
     * @param updateSupport 已存在扩展记录时是否允许覆盖更新
     * @return 导入结果（valid=false 时 errors 为逐行错误）
     */
    ErpExtImportRespVO importProductExt(List<ErpExtProductImportExcelVO> list, boolean updateSupport);

}
