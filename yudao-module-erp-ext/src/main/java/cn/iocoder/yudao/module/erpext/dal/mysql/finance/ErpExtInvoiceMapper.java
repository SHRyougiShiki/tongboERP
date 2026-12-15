package cn.iocoder.yudao.module.erpext.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtInvoicePageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 发票登记 Mapper
 */
@Mapper
public interface ErpExtInvoiceMapper extends BaseMapperX<ErpExtInvoiceDO> {

    default ErpExtInvoiceDO selectByInvoiceNo(Integer direction, String invoiceNo) {
        return selectOne(new LambdaQueryWrapperX<ErpExtInvoiceDO>()
                .eq(ErpExtInvoiceDO::getDirection, direction)
                .eq(ErpExtInvoiceDO::getInvoiceNo, invoiceNo));
    }

    default List<ErpExtInvoiceDO> selectListByLink(Integer linkType, Long linkId) {
        return selectList(new LambdaQueryWrapperX<ErpExtInvoiceDO>()
                .eq(ErpExtInvoiceDO::getLinkType, linkType)
                .eq(ErpExtInvoiceDO::getLinkId, linkId)
                .orderByAsc(ErpExtInvoiceDO::getId));
    }

    default PageResult<ErpExtInvoiceDO> selectPage(ErpExtInvoicePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<ErpExtInvoiceDO>()
                .likeIfPresent(ErpExtInvoiceDO::getInvoiceNo, reqVO.getInvoiceNo())
                .eqIfPresent(ErpExtInvoiceDO::getDirection, reqVO.getDirection())
                .eqIfPresent(ErpExtInvoiceDO::getPartyId, reqVO.getPartyId())
                .eqIfPresent(ErpExtInvoiceDO::getLinkType, reqVO.getLinkType())
                .eqIfPresent(ErpExtInvoiceDO::getLinkId, reqVO.getLinkId())
                .betweenIfPresent(ErpExtInvoiceDO::getInvoiceDate, reqVO.getInvoiceDateStart(), reqVO.getInvoiceDateEnd())
                .orderByDesc(ErpExtInvoiceDO::getId));
    }

}
