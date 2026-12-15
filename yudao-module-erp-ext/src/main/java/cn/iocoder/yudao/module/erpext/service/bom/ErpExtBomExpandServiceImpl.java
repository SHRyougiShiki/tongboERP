package cn.iocoder.yudao.module.erpext.service.bom;

import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomExpandReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomExpandRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomLineDO;
import cn.iocoder.yudao.module.erpext.dal.mysql.bom.ErpExtBomLineMapper;
import cn.iocoder.yudao.module.erpext.dal.mysql.bom.ErpExtBomMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBomSupplyTypeEnum;
import cn.iocoder.yudao.module.erpext.enums.ErpExtLifecycleStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_CYCLE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_EXPAND_DEPTH_EXCEEDED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_EXPAND_QUANTITY_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_EXPAND_TOO_LARGE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_NOT_ACTIVE;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BOM_PRODUCT_REQUIRED;

/**
 * BOM 多级展开 Service 实现类
 */
@Service
@Validated
public class ErpExtBomExpandServiceImpl implements ErpExtBomExpandService {

    private static final int MAX_DEPTH = 30;
    private static final int MAX_NODES = 5000;
    private static final int SCALE = 6;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Resource
    private ErpExtBomMapper bomMapper;

    @Resource
    private ErpExtBomLineMapper bomLineMapper;

    @Resource
    private ErpExtBomService bomService;

    @Override
    public ErpExtBomExpandRespVO expand(ErpExtBomExpandReqVO reqVO) {
        if (reqVO == null || reqVO.getProductId() == null) {
            throw exception(BOM_PRODUCT_REQUIRED);
        }
        BigDecimal rootQty = reqVO.getQuantity() != null ? reqVO.getQuantity() : BigDecimal.ONE;
        if (rootQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw exception(BOM_EXPAND_QUANTITY_INVALID);
        }
        LocalDate date = reqVO.getDate() != null ? reqVO.getDate() : LocalDate.now();

        ErpExtBomDO rootBom;
        if (reqVO.getBomId() != null) {
            rootBom = bomMapper.selectById(reqVO.getBomId());
            if (rootBom == null || !rootBom.getProductId().equals(reqVO.getProductId())
                    || !ErpExtLifecycleStatusEnum.ACTIVE.getStatus().equals(rootBom.getStatus())
                    || !isEffectiveOnDate(rootBom, date)) {
                throw exception(BOM_NOT_ACTIVE);
            }
        } else {
            rootBom = bomService.resolveActiveBom(reqVO.getProductId(), date);
            if (rootBom == null) {
                throw exception(BOM_NOT_ACTIVE);
            }
        }

        int[] nodeCount = {1};
        ErpExtBomExpandRespVO root = new ErpExtBomExpandRespVO();
        root.setProductId(reqVO.getProductId());
        root.setLevel(0);
        root.setBomId(rootBom.getId());
        root.setBomVersion(rootBom.getVersion());
        root.setQuantity(rootQty.setScale(SCALE, RoundingMode.HALF_UP));
        root.setNetCumulativeQty(rootQty.setScale(SCALE, RoundingMode.HALF_UP));
        root.setCumulativeQty(rootQty.setScale(SCALE, RoundingMode.HALF_UP));
        root.setExpanded(true);

        List<Long> path = new ArrayList<>();
        path.add(reqVO.getProductId());
        Set<Long> ancestors = new HashSet<>();
        ancestors.add(reqVO.getProductId());
        root.setChildren(expandChildren(rootBom, root.getNetCumulativeQty(), root.getCumulativeQty(),
                1, date, ancestors, path, nodeCount));
        return root;
    }

    private List<ErpExtBomExpandRespVO> expandChildren(ErpExtBomDO bom, BigDecimal parentNet, BigDecimal parentGross,
                                                       int level, LocalDate date, Set<Long> ancestors,
                                                       List<Long> path, int[] nodeCount) {
        List<ErpExtBomExpandRespVO> children = new ArrayList<>();
        for (ErpExtBomLineDO line : bomLineMapper.selectListByBomId(bom.getId())) {
            if (level > MAX_DEPTH) {
                throw exception(BOM_EXPAND_DEPTH_EXCEEDED, MAX_DEPTH);
            }
            nodeCount[0]++;
            if (nodeCount[0] > MAX_NODES) {
                throw exception(BOM_EXPAND_TOO_LARGE, MAX_NODES);
            }
            BigDecimal lossRate = line.getLossRate() != null ? line.getLossRate() : BigDecimal.ZERO;
            BigDecimal net = parentNet.multiply(line.getQuantity()).setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal gross = parentGross.multiply(line.getQuantity())
                    .multiply(BigDecimal.ONE.add(lossRate.movePointLeft(2)))
                    .setScale(SCALE, RoundingMode.HALF_UP);

            ErpExtBomExpandRespVO node = new ErpExtBomExpandRespVO();
            node.setProductId(line.getComponentProductId());
            node.setLevel(level);
            node.setLineNo(line.getLineNo());
            node.setQuantity(line.getQuantity());
            node.setLossRate(lossRate);
            node.setSupplyType(line.getSupplyType());
            node.setProcessNo(line.getProcessNo());
            node.setNetCumulativeQty(net);
            node.setCumulativeQty(gross);
            node.setExpanded(false);

            // 仅「自制」子件且存在有效 BOM 时继续展开；采购/委外为叶子
            if (ErpExtBomSupplyTypeEnum.SELF_MAKE.getType().equals(line.getSupplyType())) {
                Long componentId = line.getComponentProductId();
                ErpExtBomDO childBom = bomService.resolveActiveBom(componentId, date);
                if (childBom != null) {
                    if (ancestors.contains(componentId)) {
                        path.add(componentId);
                        throw exception(BOM_CYCLE, path.stream().map(String::valueOf).collect(Collectors.joining(" → ")));
                    }
                    node.setBomId(childBom.getId());
                    node.setBomVersion(childBom.getVersion());
                    node.setExpanded(true);
                    ancestors.add(componentId);
                    path.add(componentId);
                    node.setChildren(expandChildren(childBom, net, gross, level + 1, date, ancestors, path, nodeCount));
                    path.remove(path.size() - 1);
                    ancestors.remove(componentId);
                }
            }
            children.add(node);
        }
        return children;
    }

    private static boolean isEffectiveOnDate(ErpExtBomDO bom, LocalDate date) {
        if (bom.getEffectiveDate() == null || date.isBefore(bom.getEffectiveDate())) {
            return false;
        }
        return bom.getExpireDate() == null || !date.isAfter(bom.getExpireDate());
    }

}
