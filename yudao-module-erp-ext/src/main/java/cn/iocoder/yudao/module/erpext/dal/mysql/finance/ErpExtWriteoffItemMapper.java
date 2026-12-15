package cn.iocoder.yudao.module.erpext.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtWriteoffItemDO;
import cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 收付款核销明细 Mapper
 */
@Mapper
public interface ErpExtWriteoffItemMapper extends BaseMapperX<ErpExtWriteoffItemDO> {

    default List<ErpExtWriteoffItemDO> selectListByBill(Integer billType, Long billId) {
        return selectList(new LambdaQueryWrapperX<ErpExtWriteoffItemDO>()
                .eq(ErpExtWriteoffItemDO::getBillType, billType)
                .eq(ErpExtWriteoffItemDO::getBillId, billId)
                .orderByAsc(ErpExtWriteoffItemDO::getId));
    }

    default List<ErpExtWriteoffItemDO> selectActiveListByReceipt(Integer receiptType, Long receiptId) {
        return selectList(new LambdaQueryWrapperX<ErpExtWriteoffItemDO>()
                .eq(ErpExtWriteoffItemDO::getReceiptType, receiptType)
                .eq(ErpExtWriteoffItemDO::getReceiptId, receiptId)
                .eq(ErpExtWriteoffItemDO::getStatus, ErpExtWriteoffStatusEnum.ACTIVE.getStatus())
                .orderByAsc(ErpExtWriteoffItemDO::getId));
    }

    default List<ErpExtWriteoffItemDO> selectList(Integer receiptType, Long receiptId,
                                                  Integer billType, Long billId) {
        return selectList(new LambdaQueryWrapperX<ErpExtWriteoffItemDO>()
                .eqIfPresent(ErpExtWriteoffItemDO::getReceiptType, receiptType)
                .eqIfPresent(ErpExtWriteoffItemDO::getReceiptId, receiptId)
                .eqIfPresent(ErpExtWriteoffItemDO::getBillType, billType)
                .eqIfPresent(ErpExtWriteoffItemDO::getBillId, billId)
                .orderByDesc(ErpExtWriteoffItemDO::getId));
    }

}
