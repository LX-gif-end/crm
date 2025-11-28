//package com.crm.security.filter;
//
//import com.alibaba.fastjson.JSON;
//import com.crm.common.result.Result;
//import com.crm.security.cache.TokenStoreCache;
//import com.crm.security.user.SecurityUser;
//import com.crm.security.utils.TokenUtils;
//import jakarta.servlet.Filter;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.ServletRequest;
//import jakarta.servlet.ServletResponse;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import java.io.IOException;
//import java.util.List;
//
//@Component
//public class SalesDeptFilter implements Filter {
//    @Autowired
//    private TokenStoreCache tokenStoreCache;
//
//    @Override
//    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
//            throws IOException, ServletException {
//        HttpServletRequest req = (HttpServletRequest) request;
//        HttpServletResponse res = (HttpServletResponse) response;
//        String url = req.getRequestURI();
//
//        String accessToken = TokenUtils.getAccessToken(req);
//
//        // 2. 仅拦截客户列表接口，且排除管理员（未登录时也放行，由其他过滤器处理）
//        if (url.contains("/customer/page") && accessToken != null && !SecurityUser.isAdmin()) {
//            // 3. 修复：类型统一为Integer（与部门ID类型一致）
//            List<Integer> accessibleDeptIds = tokenStoreCache.getAccessibleDeptIds(accessToken);
//            if (accessibleDeptIds == null || accessibleDeptIds.isEmpty()) {
//                res.setContentType("application/json;charset=UTF-8");
//                res.getWriter().write(JSON.toJSONString(Result.error("无部门权限")));
//                return;
//            }
//            // 将可访问部门ID放入请求参数，供后续查询使用
//            req.setAttribute("accessibleDeptIds", accessibleDeptIds);
//        }
//        chain.doFilter(request, response);
//    }
//}
