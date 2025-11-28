package com.crm.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.common.exception.ServerException;
import com.crm.common.result.PageResult;
import com.crm.convert.ContractConvert;
import com.crm.entity.*;
import com.crm.enums.ContractStatus;
import com.crm.mapper.*;
import com.crm.query.ApprovalQuery;
import com.crm.query.ContractQuery;
import com.crm.query.ContractTrendQuery;
import com.crm.query.IdQuery;
import com.crm.security.user.SecurityUser;
import com.crm.service.ContractService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crm.service.EmailService;
import com.crm.vo.ContractTrendVO;
import com.crm.vo.ContractVO;
import com.crm.vo.ProductVO;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import io.micrometer.common.util.StringUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.crm.utils.NumberUtils.generateContractNumber;


/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author crm
 * @since 2025-10-12
 */
@Service
@AllArgsConstructor
@Slf4j
public class ContractServiceImpl extends ServiceImpl<ContractMapper, Contract> implements ContractService {
    private final ContractProductMapper contractProductMapper;
    private final ProductMapper productMapper;
    private final CustomerMapper customerMapper;
    private final ContractMapper contractMapper;
    private final ApprovalMapper approvalMapper;
    private final ManagerMapper managerMapper;
    private final EmailService emailService;

    @Override
    public PageResult<ContractVO> getPage(ContractQuery  query){
        Page<ContractVO> page=new Page<>();
        MPJLambdaWrapper<Contract> wrapper=new MPJLambdaWrapper<>();
        if(StringUtils.isNotBlank(query.getName())){
            wrapper.like(Contract::getName,query.getName());
        }
        if (query.getCustomerId() != null){
            wrapper.eq(Contract::getCustomerId,query.getCustomerId());
        }
        if (StringUtils.isNotBlank(query.getNumber())){
            wrapper.like(Contract::getNumber,query.getNumber());
        }
        if (query.getStatus() != null){
            wrapper.eq(Contract::getStatus,query.getStatus());
        }
        wrapper.orderByDesc(Contract::getCreateTime);
        Integer managerId= SecurityUser.getManagerId();
        wrapper.selectAll(Contract.class)
                .selectAs(Customer::getName,ContractVO::getCustomerName)
                .leftJoin(Customer.class,Customer::getId,Contract::getCustomerId)
                .eq(Contract::getOwnerId,managerId);

        Page<ContractVO> result=baseMapper.selectJoinPage(page,ContractVO.class,wrapper);
        //查询合同签署的商品信息
        if (!result.getRecords().isEmpty()){
            result.getRecords().forEach(contractVO -> {
                System.out.println(contractVO.getId());
                List<ContractProduct> contractProducts= contractProductMapper.selectList(new LambdaQueryWrapper<ContractProduct>().eq(ContractProduct::getCId,contractVO.getId()));
                contractVO.setProducts(ContractConvert.INSTANCE.convertToProductVOList(contractProducts));
            });
        }
        return new PageResult<>(result.getRecords(),result.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdate(ContractVO contractVO){
        boolean isNew=contractVO.getId() == null;

        log.info("=== 开始保存合同 ===");
        log.info("合同名称: {}, 是否新增: {}", contractVO.getName(), isNew);
        log.info("客户ID: {}", contractVO.getCustomerId());
        log.info("商品数量: {}", contractVO.getProducts() != null ? contractVO.getProducts().size() : 0);

        if (contractVO.getProducts() != null) {
            for (ProductVO product : contractVO.getProducts()) {
                log.info("商品数据 - ID: {}, 名称: {}, 数量: {}, 单价: {}",
                        product.getPId(), product.getPName(), product.getCount(), product.getPrice());
            }
        }


        // 数据校验
        validateContractData(contractVO);

        if (isNew && baseMapper.exists(new LambdaQueryWrapper<Contract>().eq(Contract::getName,contractVO.getName()))){
            throw new ServerException("合同名称已存在,请勿重复添加");
        }
        // 转换并保存合同关系
        Contract contract=ContractConvert.INSTANCE.convert(contractVO);
        contract.setCreaterId(SecurityUser.getManagerId());
        contract.setOwnerId(SecurityUser.getManagerId());

        // 强制设置状态值 - 确保不为空
        if (contract.getStatus() == null) {
            contract.setStatus(0);
        }


        if (isNew) {
            contract.setNumber(generateContractNumber());
            log.info("准备插入合同，合同编号: {}", contract.getNumber());
            int insertResult = baseMapper.insert(contract);
            log.info("合同插入结果: {}", insertResult > 0 ? "成功" : "失败");

            // 设置合同ID用于商品关联
            contractVO.setId(contract.getId());
            log.info("新合同ID: {}", contract.getId());
        } else {
            Contract oldContract = baseMapper.selectById(contract.getId());
            if (oldContract == null) {
                throw new ServerException("合同不存在");
            }
            if (oldContract.getStatus() == 1) {
                throw new ServerException("合同正在审核中,请勿执行修改操作");
            }
            int updateResult = baseMapper.updateById(contract);
            log.info("合同更新结果: {}", updateResult > 0 ? "成功" : "失败");
        }

        // 处理合同商品关系
        if (contractVO.getProducts() != null) {
            log.info("开始处理合同商品，商品数量: {}", contractVO.getProducts().size());
            handleContractProducts(contractVO.getId(), contractVO.getProducts(), isNew);
        } else {
            log.info("合同没有商品需要处理");
        }

        log.info("合同保存完成");

//        if (isNew){
//            contract.setNumber(generateContractNumber());
//            baseMapper.insert(contract);
//
//            // 设置合同ID用于商品关联
//            contractVO.setId(contract.getId());
//        }else {
//            Contract oldContract=baseMapper.selectById(contract.getId());
//            if (oldContract== null){
//                throw new ServerException("合同不存在");
//            }
//            if (oldContract.getStatus()==1){
//                throw new ServerException("合同正在审核中,请勿执行修改操作");
//            }
//            baseMapper.updateById(contract);
//        }
//        //处理合同商品关系
//        if (contractVO.getProducts() != null) {
//            handleContractProducts(contractVO.getId(), contractVO.getProducts(), isNew);
//        }
    }

    /**
     * 数据校验
     */
    private void validateContractData(ContractVO contractVO) {
        // 合同名称必填
        if (StringUtils.isBlank(contractVO.getName())) {
            throw new ServerException("合同名称不能为空");
        }

        // 客户必选
        if (contractVO.getCustomerId() == null) {
            throw new ServerException("请选择客户");
        }

        // 时间校验
        if (contractVO.getStartTime() != null && contractVO.getEndTime() != null) {
            if (contractVO.getEndTime().isBefore(contractVO.getStartTime())) {
                throw new ServerException("合同结束时间不能早于开始时间");
            }
        }


        // 签约时间校验
        if (contractVO.getSignTime() == null) {
            throw new ServerException("签约时间不能为空");
        }
    }


    @Override
    public Map<String, Object> getTodayApprovalStats() {
        Map<String, Object> stats = new HashMap<>();

        // 获取当天开始和结束时间
        LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.now().with(LocalTime.MAX);

        log.info("统计当日审核数据 - 开始时间: {}, 结束时间: {}", todayStart, todayEnd);

        try {
            // 统计当日发起的审核数量（合同状态变为审核中）
            Long todayInitiatedCount = baseMapper.selectCount(new LambdaQueryWrapper<Contract>()
                    .eq(Contract::getStatus, 1) // 审核中
                    .ge(Contract::getUpdateTime, todayStart)
                    .le(Contract::getUpdateTime, todayEnd));

            // 统计当日审核通过的合同数量
            Long todayApprovedCount = baseMapper.selectCount(new LambdaQueryWrapper<Contract>()
                    .eq(Contract::getStatus, 2) // 审核通过
                    .ge(Contract::getUpdateTime, todayStart)
                    .le(Contract::getUpdateTime, todayEnd));

            // 统计当日审核不通过的合同数量
            Long todayRejectedCount = baseMapper.selectCount(new LambdaQueryWrapper<Contract>()
                    .eq(Contract::getStatus, 3) // 审核不通过
                    .ge(Contract::getUpdateTime, todayStart)
                    .le(Contract::getUpdateTime, todayEnd));

            // 统计当日总审核记录数量
            Long todayTotalApprovalRecords = approvalMapper.selectCount(new LambdaQueryWrapper<Approval>()
                    .eq(Approval::getType, 0) // 合同审核类型
                    .ge(Approval::getCreateTime, todayStart)
                    .le(Approval::getCreateTime, todayEnd));

            stats.put("todayInitiatedCount", todayInitiatedCount != null ? todayInitiatedCount : 0);
            stats.put("todayApprovedCount", todayApprovedCount != null ? todayApprovedCount : 0);
            stats.put("todayRejectedCount", todayRejectedCount != null ? todayRejectedCount : 0);
            stats.put("todayTotalApprovalRecords", todayTotalApprovalRecords != null ? todayTotalApprovalRecords : 0);
            stats.put("todayTotalApprovalCount", todayApprovedCount + todayRejectedCount); // 当日完成的审核总数

            log.info("当日审核统计结果 - 发起: {}, 通过: {}, 拒绝: {}, 总记录: {}",
                    todayInitiatedCount, todayApprovedCount, todayRejectedCount, todayTotalApprovalRecords);

        } catch (Exception e) {
            log.error("统计当日审核数据失败", e);
            // 设置默认值
            stats.put("todayInitiatedCount", 0);
            stats.put("todayApprovedCount", 0);
            stats.put("todayRejectedCount", 0);
            stats.put("todayTotalApprovalRecords", 0);
            stats.put("todayTotalApprovalCount", 0);
        }

        return stats;
    }
    @Override
    public Map<String, Object> getContractOverview() {
        Map<String, Object> overview = new HashMap<>();

        try {
            // 合同总数
            Long totalCount = baseMapper.selectCount(new LambdaQueryWrapper<Contract>()
                    .ne(Contract::getDeleteFlag, 1));

            // 审核中合同数量
            Long reviewingCount = baseMapper.selectCount(new LambdaQueryWrapper<Contract>()
                    .eq(Contract::getStatus, 1)
                    .ne(Contract::getDeleteFlag, 1));

            // 审核通过合同数量
            Long approvedCount = baseMapper.selectCount(new LambdaQueryWrapper<Contract>()
                    .eq(Contract::getStatus, 2)
                    .ne(Contract::getDeleteFlag, 1));

            // 审核不通过合同数量
            Long rejectedCount = baseMapper.selectCount(new LambdaQueryWrapper<Contract>()
                    .eq(Contract::getStatus, 3)
                    .ne(Contract::getDeleteFlag, 1));

            // 初始化合同数量
            Long initialCount = baseMapper.selectCount(new LambdaQueryWrapper<Contract>()
                    .eq(Contract::getStatus, 0)
                    .ne(Contract::getDeleteFlag, 1));

            // 合同总金额
            List<Contract> contracts = baseMapper.selectList(new LambdaQueryWrapper<Contract>()
                    .ne(Contract::getDeleteFlag, 1));
            BigDecimal totalAmount = contracts.stream()
                    .map(Contract::getAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            overview.put("totalCount", totalCount != null ? totalCount : 0);
            overview.put("reviewingCount", reviewingCount != null ? reviewingCount : 0);
            overview.put("approvedCount", approvedCount != null ? approvedCount : 0);
            overview.put("rejectedCount", rejectedCount != null ? rejectedCount : 0);
            overview.put("initialCount", initialCount != null ? initialCount : 0);
            overview.put("totalAmount", totalAmount != null ? totalAmount : BigDecimal.ZERO);
            overview.put("averageAmount", totalCount > 0 ? totalAmount.divide(new BigDecimal(totalCount), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO);

        } catch (Exception e) {
            log.error("获取合同概览数据失败", e);
            overview.put("totalCount", 0);
            overview.put("reviewingCount", 0);
            overview.put("approvedCount", 0);
            overview.put("rejectedCount", 0);
            overview.put("initialCount", 0);
            overview.put("totalAmount", BigDecimal.ZERO);
            overview.put("averageAmount", BigDecimal.ZERO);
        }

        return overview;
    }

    @Override
    public void startApproval(IdQuery idQuery){
        Contract contract=baseMapper.selectById(idQuery.getId());
        if (contract==null){
            throw new ServerException("合同不存在");
        }
        if (contract.getStatus()!=0){
            throw new ServerException("该合同已审核通过,请勿重复提交");
        }
        contract.setStatus(1);
        baseMapper.updateById(contract);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approvalContract(ApprovalQuery query){
        Contract contract=baseMapper.selectById(query.getId());
        if (contract==null){
            throw new ServerException("合同不存在");
        }

        if (contract.getStatus()!=1){
            throw new ServerException("该合同还未发起审核或已审核,请勿重复提交");
        }
        //添加审核内容，判断审核状态
        ContractStatus contractStatus = query.getType() == 0 ? ContractStatus.APPROVED : ContractStatus.REJECTED;
        String approvalContent = query.getComment();

        Approval approval=new Approval();
        approval.setType(0);
        approval.setStatus(query.getType());
        approval.setCreaterId(SecurityUser.getManagerId());
        approval.setContractId(contract.getId());
        approval.setComment(approvalContent);
        approvalMapper.insert(approval);
        contract.setStatus(contractStatus.getValue());
        baseMapper.updateById(contract);

        // 如果审核通过，发送邮件通知
        if (query.getType() == 0) {
            try {
                sendApprovalEmail(contract, approvalContent);
            } catch (Exception e) {
                log.error("发送审核通知邮件失败，但不影响审核流程", e);
            }
        }
    }

    /**
     * 发送合同审核通过邮件
     */
    private void sendApprovalEmail(Contract contract, String approvalContent) {
        try {
            // 获取合同创建人信息
            Manager creator = managerMapper.selectById(contract.getCreaterId());
            if (creator != null && StringUtils.isNotBlank(creator.getEmail())) {
                // 构建邮件内容
                String subject = "合同审核通过通知 - " + contract.getName();
                String content = buildEmailContent(contract, approvalContent);

                // 发送邮件（这里需要实现邮件发送服务）
                emailService.sendEmail(creator.getEmail(), subject, content);
                log.info("合同审核通过邮件发送成功 - 合同ID: {}, 收件人: {}", contract.getId(), creator.getEmail());
            } else {
                log.warn("合同创建人邮箱为空，无法发送通知邮件 - 合同ID: {}", contract.getId());
            }
        } catch (Exception e) {
            log.error("发送合同审核通过邮件失败 - 合同ID: {}", contract.getId(), e);
            // 邮件发送失败不应影响主流程
        }
    }

    /**
     * 构建邮件内容
     */
    private String buildEmailContent(Contract contract, String approvalContent) {
        return String.format(
                "尊敬的销售：\n\n" +
                        "您提交的合同【%s】（编号：%s）已审核通过。\n\n" +
                        "合同金额：%s元\n" +
                        "客户名称：%s\n" +
                        "审核意见：%s\n\n" +
                        "请及时跟进后续工作。\n\n" +
                        "系统自动通知",
                contract.getName(),
                contract.getNumber(),
                contract.getAmount(),
                getCustomerName(contract.getCustomerId()),
                approvalContent
        );
    }

    /**
     * 获取客户名称
     */
    private String getCustomerName(Integer customerId) {
        Customer customer = customerMapper.selectById(customerId);
        return customer != null ? customer.getName() : "未知客户";
    }


    private void handleContractProducts(Integer contractId, List<ProductVO> newProductList,boolean isNew){
        //if (newProductList == null )return;
        log.info("处理合同商品，合同ID: {}, 接收商品数量: {}", contractId, newProductList.size());
        log.info("新商品列表: {}", newProductList);
        if (newProductList == null || newProductList.isEmpty()) {
            log.info("合同 {} 没有商品需要处理", contractId);
            // 如果是修改操作且清空了商品，需要删除原有商品并恢复库存
            if (!isNew) {
                restoreStockForContract(contractId);
            }
            return;
        }

        // 过滤掉无效的商品（ID为null的）
        List<ProductVO> validProducts = newProductList.stream()
                .filter(p -> p != null && p.getPId() != null)
                .collect(Collectors.toList());

        if (validProducts.isEmpty()) {
            log.warn("所有商品ID都为null，跳过商品处理");
            return;
        }
        List<ContractProduct> oldProducts= contractProductMapper.selectList(
                new LambdaQueryWrapper<ContractProduct>().eq(ContractProduct::getCId,contractId));
        // 检查库存是否足够
        checkStockAvailability(validProducts, oldProducts, isNew);
        //1.新增商品
        List<ProductVO> newAdded=newProductList.stream()
                .filter(np -> oldProducts.stream().noneMatch(op -> op.getPId().equals(np.getPId())))
                .toList();
        for (ProductVO p : newAdded){
            Product product=checkProductStock(p.getPId(),p.getCount());
            if (product == null) {
                throw new ServerException("商品不存在: " + p.getPId());
            }
            // 再次校验库存（防止并发导致库存不足）
            if (product.getStock() < p.getCount()) {
                throw new ServerException(String.format("商品【%s】库存不足，当前库存：%d，需求数量：%d",
                        product.getName(), product.getStock(), p.getCount()));
            }
            decreaseStock(product,p.getCount());
            ContractProduct cp=buildContractProduct(contractId,product,p.getCount());
            contractProductMapper.insert(cp);
            log.info("新增合同商品: 合同ID={}, 商品ID={}, 数量={}", contractId, product.getId(), p.getCount());
        }
        //2.修改数量
        List<ProductVO> changed=newProductList.stream()
                .filter(np -> oldProducts.stream()
                        .anyMatch(op -> op.getPId().equals(np.getPId()) && !op.getCount().equals(np.getCount())))
                .toList();
        for (ProductVO p : changed){
            ContractProduct old=oldProducts.stream()
                    .filter(op -> op.getPId().equals(p.getPId()))
                    .findFirst().orElseThrow();

            Product product=checkProductStock(p.getPId(),0);
            int diff=p.getCount() - old.getCount();

            //库存调整
            if (diff > 0) decreaseStock(product,diff);
            else if (diff < 0) increaseStock(product,-diff);

            //更新合同商品
            old.setCount(p.getCount());
            old.setPrice(product.getPrice());
            old.setTotalPrice(product.getPrice().multiply(BigDecimal.valueOf(p.getCount())));
            contractProductMapper.updateById(old);
        }
        //3.删除商品
        List<ContractProduct> removed=oldProducts.stream()
                .filter(op -> newProductList.stream().noneMatch(np -> np.getPId().equals(op.getPId())))
                .toList();
        for (ContractProduct rm : removed){
            Product product=productMapper.selectById(rm.getPId());
            if (product != null) increaseStock(product,rm.getCount());
            contractProductMapper.deleteById(rm.getPId());
        }

    }

    /**
     * 检查库存是否足够
     */
    private void checkStockAvailability(List<ProductVO> newProducts, List<ContractProduct> oldProducts, boolean isNew) {
        for (ProductVO newProduct : newProducts) {
            Product product = productMapper.selectById(newProduct.getPId());
            if (product == null) {
                throw new ServerException("商品不存在: " + newProduct.getPId());
            }

            int requiredStock = newProduct.getCount();

            // 修改场景：减去原有已占用库存，只需校验新增部分
            if (!isNew) {
                int oldCount = oldProducts.stream()
                        .filter(op -> op.getPId().equals(newProduct.getPId()))
                        .mapToInt(ContractProduct::getCount)
                        .findFirst()
                        .orElse(0);
                requiredStock -= oldCount;
            }

            // 仅当需要新增库存时才校验
            if (requiredStock > 0 && product.getStock() < requiredStock) {
                throw new ServerException(String.format("商品【%s】库存不足，当前库存：%d，需新增：%d",
                        product.getName(), product.getStock(), requiredStock));
            }
        }
    }

    /**
     * 恢复合同所有商品的库存
     */
    private void restoreStockForContract(Integer contractId) {
        List<ContractProduct> oldProducts = contractProductMapper.selectList(
                new LambdaQueryWrapper<ContractProduct>().eq(ContractProduct::getCId, contractId));

        for (ContractProduct product : oldProducts) {
            Product dbProduct = productMapper.selectById(product.getPId());
            if (dbProduct != null) {
                increaseStock(dbProduct, product.getCount());
                log.info("恢复商品库存: 合同ID={}, 商品ID={}, 数量={}", contractId, dbProduct.getId(), product.getCount());
            }
        }
        // 删除所有关联商品记录
        if (!oldProducts.isEmpty()) {
            contractProductMapper.delete(new LambdaQueryWrapper<ContractProduct>().eq(ContractProduct::getCId, contractId));
            log.info("删除合同商品关联记录: 合同ID={}", contractId);
        }
    }

    private ContractProduct buildContractProduct(Integer contractId, Product  product,int count){
        ContractProduct contractProduct=new ContractProduct();
        contractProduct.setPId(product.getId());
        contractProduct.setCId(contractId);
        contractProduct.setPName(product.getName());
        contractProduct.setPrice(product.getPrice());
        contractProduct.setCount(count);
        contractProduct.setTotalPrice(product.getPrice().multiply(new BigDecimal( count)));
        return contractProduct;
    }

    private Product checkProductStock(Integer productId,int count){
        Product product=productMapper.selectById(productId);
        if (product == null){
            throw new ServerException("商品不存在");
        }
        if (product.getStock() < count){
            throw new ServerException("商品库存不足");
        }
        return product;
    }

    /**
     * 减少库存，增加销量 - 确保事务性
     */
    private void decreaseStock(Product product, int count) {
        log.info("减少库存 - 商品: {}, 当前库存: {}, 减少数量: {}",
                product.getName(), product.getStock(), count);

        if (product.getStock() < count) {
            throw new ServerException(String.format("商品【%s】库存不足，当前库存：%d，需求数量：%d",
                    product.getName(), product.getStock(), count));
        }

        // 创建更新对象
        Product updateProduct = new Product();
        updateProduct.setId(product.getId());
        updateProduct.setStock(product.getStock() - count);
        updateProduct.setSales(product.getSales() + count);

        // 使用 updateById 确保更新
        int result = productMapper.updateById(updateProduct);

        if (result <= 0) {
            log.error("库存更新失败 - 商品ID: {}", product.getId());
            throw new ServerException("更新商品库存失败");
        }

        log.info("库存更新成功 - 新库存: {}", product.getStock() - count);
    }

    /**
     * 增加库存，减少销量 - 确保事务性
     */
    private void increaseStock(Product product, int count) {
        log.info("增加库存 - 商品: {}, 当前库存: {}, 增加数量: {}",
                product.getName(), product.getStock(), count);

        // 创建更新对象
        Product updateProduct = new Product();
        updateProduct.setId(product.getId());
        updateProduct.setStock(product.getStock() + count);
        updateProduct.setSales(Math.max(0, product.getSales() - count));

        // 使用 updateById 确保更新
        int result = productMapper.updateById(updateProduct);

        if (result <= 0) {
            log.error("库存恢复失败 - 商品ID: {}", product.getId());
            throw new ServerException("恢复商品库存失败");
        }

        log.info("库存恢复成功 - 新库存: {}", product.getStock() + count);
    }
//    private void increaseStock(Product product,int count){
//        product.setStock(product.getStock() + count);
//        product.setSales(product.getSales() - count);
//        productMapper.updateById(product);
//    }
//
//    private void decreaseStock(Product product,int count){
//        product.setStock(product.getStock() - count);
//        product.setSales(product.getSales() + count);
//        productMapper.updateById(product);
//    }
    @Override
    public ContractVO getDetail(Integer id) {
        Contract contract = baseMapper.selectById(id);
        if (contract == null) {
            throw new ServerException("合同不存在");
        }

        ContractVO contractVO = ContractConvert.INSTANCE.convertToVO(contract);

        // 获取客户名称
        Customer customer = customerMapper.selectById(contract.getCustomerId());
        if (customer != null) {
            contractVO.setCustomerName(customer.getName());
        }

        // 获取商品列表
        List<ContractProduct> contractProducts = contractProductMapper.selectList(
                new LambdaQueryWrapper<ContractProduct>().eq(ContractProduct::getCId, id));
        // 修复：为每个商品设置实时库存信息
        List<ProductVO> productVOList = new ArrayList<>();
        for (ContractProduct contractProduct : contractProducts) {
            ProductVO productVO = ContractConvert.INSTANCE.convertToProductVO(contractProduct);
            Product product = productMapper.selectById(contractProduct.getPId());

            log.info("商品ID: {}, 商品名称: {}, 数据库库存: {}, 合同商品数量: {}",
                    product != null ? product.getId() : "null",
                    product != null ? product.getName() : "null",
                    product != null ? product.getStock() : "null",
                    contractProduct.getCount());

            if (product != null) {
                productVO.setStock(product.getStock());
                productVO.setSales(product.getSales());
                log.info("设置商品库存: {}", product.getStock());
            } else {
                log.warn("商品不存在: {}", contractProduct.getPId());
            }
            productVOList.add(productVO);
        }

        contractVO.setProducts(productVOList);
        log.info("=== 获取合同详情结束 ===");

        return contractVO;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getContractPieData(ContractTrendQuery query) {
        Map<String, Object> result = new HashMap<>();

        try {
            log.info("开始获取合同饼图数据，查询参数: {}", query);

            // 构建查询条件
            LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();

            // 时间范围条件
            if (query.getStartTime() != null) {
                wrapper.ge(Contract::getCreateTime, query.getStartTime());
            }
            if (query.getEndTime() != null) {
                wrapper.le(Contract::getCreateTime, query.getEndTime());
            }

            wrapper.ne(Contract::getDeleteFlag, 1);

            List<Contract> contracts = baseMapper.selectList(wrapper);

            // 根据分组类型进行统计
            List<Map<String, Object>> pieData;
            String groupBy = query.getGroupBy() != null ? query.getGroupBy() : "status";

            switch (groupBy) {
                case "customer":
                    pieData = getCustomerPieData(contracts);
                    break;
                case "manager":
                    pieData = getManagerPieData(contracts);
                    break;
                case "status":
                default:
                    pieData = getStatusPieData(contracts);
                    break;
            }

            // 计算总数和百分比
            int total = pieData.stream()
                    .mapToInt(item -> ((Number) item.get("value")).intValue())
                    .sum();

            // 设置百分比
            pieData.forEach(item -> {
                int value = ((Number) item.get("value")).intValue();
                double percentage = total > 0 ? (value * 100.0 / total) : 0;
                item.put("percentage", String.format("%.1f%%", percentage));
            });

            result.put("success", true);
            result.put("data", pieData);
            result.put("total", total);
            result.put("groupBy", groupBy);

            log.info("合同饼图数据获取成功，总数: {}", total);

        } catch (Exception e) {
            log.error("获取合同饼图数据失败", e);
            result.put("success", false);
            result.put("message", "获取数据失败");
            result.put("data", new ArrayList<>());
            result.put("total", 0);
        }

        return result;
    }
    /**
     * 按状态统计饼图数据
     */
    private List<Map<String, Object>> getStatusPieData(List<Contract> contracts) {
        Map<Integer, Long> statusCountMap = contracts.stream()
                .collect(Collectors.groupingBy(
                        Contract::getStatus,
                        Collectors.counting()
                ));

        List<Map<String, Object>> pieData = new ArrayList<>();

        // 初始化所有状态
        Map<Integer, String> statusMap = new HashMap<>();
        statusMap.put(0, "初始化");
        statusMap.put(1, "审核中");
        statusMap.put(2, "审核通过");
        statusMap.put(3, "审核未通过");

        for (Map.Entry<Integer, String> entry : statusMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("name", entry.getValue());
            item.put("value", statusCountMap.getOrDefault(entry.getKey(), 0L));
            item.put("status", entry.getKey());
            pieData.add(item);
        }

        return pieData;
    }

    /**
     * 按客户统计饼图数据
     */
    private List<Map<String, Object>> getCustomerPieData(List<Contract> contracts) {
        // 按客户分组统计
        Map<Integer, Long> customerCountMap = contracts.stream()
                .collect(Collectors.groupingBy(
                        Contract::getCustomerId,
                        Collectors.counting()
                ));

        List<Map<String, Object>> pieData = new ArrayList<>();

        // 获取客户名称
        for (Map.Entry<Integer, Long> entry : customerCountMap.entrySet()) {
            Customer customer = customerMapper.selectById(entry.getKey());
            if (customer != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", customer.getName());
                item.put("value", entry.getValue());
                item.put("customerId", entry.getKey());
                pieData.add(item);
            }
        }

        // 按数量排序
        pieData.sort((a, b) -> Long.compare(
                ((Long) b.get("value")),
                ((Long) a.get("value"))
        ));

        // 只显示前10个，其他的归为"其他"
        if (pieData.size() > 10) {
            List<Map<String, Object>> top10 = pieData.subList(0, 10);
            long otherCount = pieData.subList(10, pieData.size()).stream()
                    .mapToLong(item -> ((Long) item.get("value")))
                    .sum();

            if (otherCount > 0) {
                Map<String, Object> otherItem = new HashMap<>();
                otherItem.put("name", "其他");
                otherItem.put("value", otherCount);
                otherItem.put("customerId", -1);
                top10.add(otherItem);
            }

            return top10;
        }

        return pieData;
    }

    /**
     * 按销售统计饼图数据
     */
    private List<Map<String, Object>> getManagerPieData(List<Contract> contracts) {
        // 按销售分组统计
        Map<Integer, Long> managerCountMap = contracts.stream()
                .collect(Collectors.groupingBy(
                        Contract::getOwnerId,
                        Collectors.counting()
                ));

        List<Map<String, Object>> pieData = new ArrayList<>();

        // 获取销售名称
        for (Map.Entry<Integer, Long> entry : managerCountMap.entrySet()) {
            Manager manager = managerMapper.selectById(entry.getKey());
            if (manager != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", manager.getNickname() + "(" + manager.getAccount() + ")");
                item.put("value", entry.getValue());
                item.put("managerId", entry.getKey());
                pieData.add(item);
            }
        }

        // 按数量排序
        pieData.sort((a, b) -> Long.compare(
                ((Long) b.get("value")),
                ((Long) a.get("value"))
        ));

        return pieData;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getContractTrend(ContractTrendQuery query) {
        Map<String, Object> result = new HashMap<>();

        try {
            log.info("开始获取合同趋势数据，查询参数: {}", query);

            // 设置默认时间范围（最近30天）
            LocalDateTime endTime = query.getEndTime() != null ? query.getEndTime() : LocalDateTime.now();
            LocalDateTime startTime = query.getStartTime() != null ? query.getStartTime() : endTime.minusDays(30);

            // 根据查询类型确定时间格式
            String dateFormat;
            switch (query.getQueryType()) {
                case "week":
                    dateFormat = "yyyy-ww";
                    break;
                case "month":
                    dateFormat = "yyyy-MM";
                    break;
                case "year":
                    dateFormat = "yyyy";
                    break;
                case "day":
                default:
                    dateFormat = "yyyy-MM-dd";
                    break;
            }

            // 构建查询条件
            LambdaQueryWrapper<Contract> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(Contract::getCreateTime, startTime);
            wrapper.le(Contract::getCreateTime, endTime);
            wrapper.ne(Contract::getDeleteFlag, 1);

            // 执行查询
            List<Contract> contracts = baseMapper.selectList(wrapper);

            // 按日期分组统计
            Map<String, Long> dateCountMap = contracts.stream()
                    .collect(Collectors.groupingBy(
                            contract -> formatDate(contract.getCreateTime(), dateFormat),
                            Collectors.counting()
                    ));

            // 按日期分组统计金额
            Map<String, BigDecimal> dateAmountMap = contracts.stream()
                    .collect(Collectors.groupingBy(
                            contract -> formatDate(contract.getCreateTime(), dateFormat),
                            Collectors.mapping(
                                    Contract::getAmount,
                                    Collectors.reducing(BigDecimal.ZERO, (a, b) -> a != null && b != null ? a.add(b) : a != null ? a : BigDecimal.ZERO)
                            )
                    ));

            // 排序日期
            List<String> dateList = new ArrayList<>(dateCountMap.keySet());
            Collections.sort(dateList);

            // 构建返回数据
            List<Long> countList = dateList.stream()
                    .map(dateCountMap::get)
                    .collect(Collectors.toList());

            List<BigDecimal> amountList = dateList.stream()
                    .map(date -> dateAmountMap.getOrDefault(date, BigDecimal.ZERO))
                    .collect(Collectors.toList());

            // 统计审核相关数据
            Map<String, Long> approvalTrendMap = getApprovalTrendData(startTime.toLocalDate(), endTime.toLocalDate(), dateFormat);

            result.put("success", true);
            result.put("dateList", dateList);
            result.put("countList", countList);
            result.put("amountList", amountList);
            result.put("approvalTrend", approvalTrendMap);
            result.put("totalCount", contracts.size());
            result.put("totalAmount", amountList.stream().reduce(BigDecimal.ZERO, BigDecimal::add));

            log.info("合同趋势数据获取成功，共{}条记录", contracts.size());

        } catch (Exception e) {
            log.error("获取合同趋势数据失败", e);
            result.put("success", false);
            result.put("message", "获取数据失败");
            result.put("dateList", new ArrayList<>());
            result.put("countList", new ArrayList<>());
            result.put("amountList", new ArrayList<>());
        }

        return result;
    }
    /**
     * 获取审核趋势数据
     */
    private Map<String, Long> getApprovalTrendData(LocalDate startDate, LocalDate endDate, String dateFormat) {
        Map<String, Long> approvalTrend = new HashMap<>();

        try {
            // 查询审核记录
            LambdaQueryWrapper<Approval> approvalWrapper = new LambdaQueryWrapper<>();
            approvalWrapper.ge(Approval::getCreateTime, startDate.atStartOfDay());
            approvalWrapper.le(Approval::getCreateTime, endDate.atTime(LocalTime.MAX));
            approvalWrapper.eq(Approval::getType, 0); // 合同审核类型

            List<Approval> approvals = approvalMapper.selectList(approvalWrapper);

            // 按日期和状态分组
            Map<String, Map<Integer, Long>> approvalMap = approvals.stream()
                    .collect(Collectors.groupingBy(
                            approval -> formatDate(approval.getCreateTime(), dateFormat),
                            Collectors.groupingBy(
                                    Approval::getStatus,
                                    Collectors.counting()
                            )
                    ));

            // 转换为前端需要的格式
            for (Map.Entry<String, Map<Integer, Long>> entry : approvalMap.entrySet()) {
                Long approvedCount = entry.getValue().getOrDefault(1, 0L); // 审核通过
                Long rejectedCount = entry.getValue().getOrDefault(2, 0L); // 审核拒绝
                approvalTrend.put(entry.getKey() + "_approved", approvedCount);
                approvalTrend.put(entry.getKey() + "_rejected", rejectedCount);
                approvalTrend.put(entry.getKey() + "_total", approvedCount + rejectedCount);
            }

        } catch (Exception e) {
            log.error("获取审核趋势数据失败", e);
        }

        return approvalTrend;
    }

    /**
     * 格式化日期
     */
    private String formatDate(LocalDateTime dateTime, String format) {
        if (dateTime == null) return "未知";

        DateTimeFormatter formatter;
        switch (format) {
            case "yyyy-ww":
                formatter = DateTimeFormatter.ofPattern("yyyy-ww");
                break;
            case "yyyy-MM":
                formatter = DateTimeFormatter.ofPattern("yyyy-MM");
                break;
            case "yyyy":
                formatter = DateTimeFormatter.ofPattern("yyyy");
                break;
            case "yyyy-MM-dd":
            default:
                formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                break;
        }

        return dateTime.format(formatter);
    }
}

