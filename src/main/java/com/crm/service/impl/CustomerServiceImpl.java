package com.crm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.common.exception.ServerException;
import com.crm.common.result.PageResult;
import com.crm.convert.CustomerConvert;
import com.crm.entity.Customer;
import com.crm.entity.SysManager;
import com.crm.mapper.CustomerMapper;
import com.crm.query.CustomerQuery;
import com.crm.query.CustomerTrendQuery;
import com.crm.query.IdQuery;
import com.crm.security.user.SecurityUser;
import com.crm.service.CustomerService;
import com.crm.service.DepartmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crm.utils.ExcelUtils;
import com.crm.vo.CustomerTrendVO;
import com.crm.vo.CustomerVO;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.crm.utils.DateUtils.*;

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
@Transactional
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer> implements CustomerService {
    private final DepartmentService departmentService;

    @Override
    public PageResult<CustomerVO> getPage(CustomerQuery query) {
        Page<CustomerVO> page = new Page<>(query.getPage(),query.getLimit());
        MPJLambdaWrapper<Customer> wrapper = selection(query);
        Page<CustomerVO> result = baseMapper.selectJoinPage(page, CustomerVO.class, wrapper);
        return new PageResult<>(result.getRecords(),result.getTotal());
    }

    @Override
    public void exportCustomer(CustomerQuery query, HttpServletResponse httpResponse) {
        MPJLambdaWrapper<Customer> wrapper = new MPJLambdaWrapper<>();
        List<Customer> customerList = baseMapper.selectJoinList(wrapper);
        ExcelUtils.writeExcel(httpResponse, customerList, "客户信息", "客户信息", CustomerVO.class);
    }

    @Override
    public void saveOrUpdate(CustomerVO customerVO) {
        LambdaQueryWrapper<Customer> wrapper = new LambdaQueryWrapper<Customer>().eq(Customer::getPhone, customerVO.getPhone());
        if (customerVO.getId() == null){
            Customer customer = baseMapper.selectOne(wrapper);
            if (customer != null){
                throw new ServerException("该手机号客户已存在，请勿重复添加");
            }
            Customer convert = CustomerConvert.INSTANCE.convert(customerVO);
            Integer managerId= SecurityUser.getManagerId();
            convert.setCreaterId(managerId);
            convert.setOwnerId(managerId);
            baseMapper.insert(convert);
        }else {
            wrapper.ne(Customer::getId,customerVO.getId());
            Customer customer = baseMapper.selectOne( wrapper);
            if (customer != null){
                throw new ServerException("该手机号客户已存在，请勿重复添加");
            }
            Customer convert = CustomerConvert.INSTANCE.convert(customerVO);
            baseMapper.updateById(convert);
        }
    }
    @Override
    public void removeCustomer(List<Integer> ids){
        removeByIds(ids);
    }

    @Override
    public void customerToPublicPool(IdQuery idQuery){
        Customer customer=baseMapper.selectById(idQuery.getId());
        if(customer==null){
            throw new ServerException("客户不存在,无法转入公海");
        }
        customer.setIsPublic(1);
        customer.setOwnerId( null);
        baseMapper.updateById(customer);
    }

    @Override
    public void publicPoolToPrivate(IdQuery idQuery){
        Customer customer=baseMapper.selectById(idQuery.getId());
        if(customer==null){
            throw new ServerException("客户不存在,无法转回个人");
        }
        customer.setIsPublic(0);
        Integer ownerId= SecurityUser.getManagerId();
        customer.setOwnerId(ownerId);
        baseMapper.updateById(customer);
    }

    private MPJLambdaWrapper<Customer> selection(CustomerQuery query) {
        MPJLambdaWrapper<Customer> wrapper = new MPJLambdaWrapper<>();

        //2.建构查询关系
        wrapper.selectAll(Customer.class)
                .selectAs("o", SysManager::getAccount, CustomerVO::getOwnerName)
                .selectAs("c", SysManager::getAccount, CustomerVO::getCreaterName)
                .leftJoin(SysManager.class, "o",SysManager::getId, Customer::getOwnerId)
                .leftJoin(SysManager.class, "c",SysManager::getId, Customer::getCreaterId);

        //3.搜索
        if (StringUtils.isNotBlank(query.getName())){
            wrapper.like(Customer::getName,query.getName());
        }
        if (StringUtils.isNotBlank(query.getPhone())){
            wrapper.like(Customer::getPhone,query.getPhone());
        }
        if (query.getLevel() != null){
            wrapper.eq(Customer::getLevel,query.getLevel());
        }
        if (query.getSource() != null){
            wrapper.eq(Customer::getSource,query.getSource());
        }
        if (query.getFollowStatus() != null){
            wrapper.eq(Customer::getFollowStatus,query.getFollowStatus());
        }
        if (query.getIsPublic() != null){
            wrapper.eq(Customer::getIsPublic,query.getIsPublic());
        }
        // 新增：部门权限过滤 - 只能查看本部门及子部门的客户
        // 管理员可以看到所有客户，普通用户只能看到本部门及子部门的客户
        if (!SecurityUser.isAdmin()) {
            try {
                Integer currentUserDeptId = SecurityUser.getManagerDeptId();
                if (currentUserDeptId != null) {
                    // 获取当前部门及其所有子部门的ID列表
                    List<Integer> deptIds = departmentService.getSelfAndChildDeptIds(currentUserDeptId);

                    // 只查看本部门及子部门销售的客户
                    wrapper.in("o.depart_id", deptIds);

                    // 调试日志（生产环境可删除）
                    System.out.println("当前用户部门ID: " + currentUserDeptId);
                    System.out.println("可查看的部门ID列表: " + deptIds);
                }
            } catch (Exception e) {
                // 如果获取部门信息失败，默认只能看到自己的客户
                wrapper.eq(Customer::getOwnerId, SecurityUser.getManagerId());
            }
        }

        //4.排序
        wrapper.orderByDesc(Customer::getCreateTime);
        return wrapper;
    }

    @Override
    public Map<String, List> getCustomerTrend(CustomerTrendQuery query) {
        System.out.println("=== 开始客户趋势查询 ===");
        System.out.println("查询参数: " + query);
        //1.X轴展示的时间
        List<String> timeList = new ArrayList<>();
        //2.Y轴展示的数据
        List<Integer> countList = new ArrayList<>();
        //3.Mapper查询返回的结果
        List<CustomerTrendVO> result;
        if ("day".equals(query.getTransactionType())){
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime localDateTime = now.truncatedTo(ChronoUnit.SECONDS);
            LocalDateTime startTime=now.withHour(0).withMinute(0).withSecond(0).truncatedTo(ChronoUnit.SECONDS);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            List<String> timeRange = new ArrayList<>();
            timeRange.add(formatter.format(startTime));
            timeRange.add(formatter.format(localDateTime));

            // 生成整点小时时间列表
            timeList = generateHourList();
            //timeList=getHourData(timeRange);
            query.setTimeRange(timeRange);
            result = baseMapper.getTradeStatistics(query);
            System.out.println("按日统计查询结果条数: " + result.size());
            System.out.println("查询结果: " + result);
        }else if("mothrange".equals(query.getTransactionType())){
            query.setTimeFormat("%Y-%m");
            timeList=getMonthInRange(query.getTimeRange().get(0),query.getTimeRange().get(1));
            result = baseMapper.getTradeStatisticsByDay(query);
        }else if ("week".equals(query.getTransactionType())){
            timeList=getWeekInRange(query.getTimeRange().get(0),query.getTimeRange().get(1));
            result = baseMapper.getTradeStatisticsByWeek(query);
        }else {
            query.setTimeFormat("%Y-%m-%d");
            timeList=getDatesInRange(query.getTimeRange().get(0),query.getTimeRange().get(1));
            result = baseMapper.getTradeStatisticsByDay(query);
        }
        System.out.println("时间点列表: " + timeList);
        System.out.println("数据库查询结果: " + result);
        // 修复数据匹配逻辑
        matchData(timeList, countList, result);

        //匹配时间点查询到的数据，没有默认0
//        List<CustomerTrendVO> finalResult = result;
//        timeList.forEach(time -> {
//            finalResult.stream().filter(item -> item.getTradeTime().equals(time)).findFirst().ifPresentOrElse(item -> {
//                countList.add(item.getTradeCount());
//            }, () -> {
//                countList.add(0);
//            });
//
//        });
        Map<String, List> trendMap = new HashMap<>();
        trendMap.put("timeList", timeList);
        trendMap.put("countList", countList);
        return trendMap;
    }
    // 生成整点小时列表 (00:00, 01:00, ..., 23:00)
    private List<String> generateHourList() {
        List<String> hours = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            hours.add(String.format("%02d:00", i));
        }
        return hours;
    }

    // 修复数据匹配逻辑
    private void matchData(List<String> timeList, List<Integer> countList, List<CustomerTrendVO> result) {
        // 先初始化所有时间为0
        for (int i = 0; i < timeList.size(); i++) {
            countList.add(0);
        }

        // 然后用查询结果覆盖
        for (CustomerTrendVO vo : result) {
            String tradeTime = vo.getTradeTime();
            // 如果数据库返回的是完整时间，提取小时部分
            if (tradeTime.length() > 5) {
                // 处理格式如 "16:28" 或 "2025-11-09 16:28:00"
                String[] parts = tradeTime.split(":");
                if (parts.length >= 2) {
                    tradeTime = parts[0] + ":00"; // 转换为整点
                }
            }

            int index = timeList.indexOf(tradeTime);
            if (index != -1) {
                countList.set(index, vo.getTradeCount());
                System.out.println("匹配成功: " + tradeTime + " -> " + vo.getTradeCount());
            } else {
                System.out.println("未匹配的时间: " + tradeTime);
            }
        }
    }

}
