package com.shanzhu.book.interceptor;

import com.shanzhu.book.model.User;
import com.shanzhu.book.utils.R;
import com.shanzhu.book.utils.TokenProcessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public class PermissionInterceptor implements HandlerInterceptor {

    @Resource
    private RedisTemplate<Object, Object> redisTemplate;

    private static final Map<String, Integer> REQUIRED_ROLES = new HashMap<>();

    static {
        REQUIRED_ROLES.put("/risk/review/pass", 2);
        REQUIRED_ROLES.put("/risk/review/reject", 2);
        REQUIRED_ROLES.put("/risk/ledger/list", 2);
        REQUIRED_ROLES.put("/risk/alert/handle", 2);
        REQUIRED_ROLES.put("/risk/writeoff/approve", 2);
        REQUIRED_ROLES.put("/risk/writeoff/reject", 2);
        REQUIRED_ROLES.put("/risk/reassess", 2);
        REQUIRED_ROLES.put("/credit/order/create", 3);
        REQUIRED_ROLES.put("/credit/material/upload", 3);
        REQUIRED_ROLES.put("/credit/order/update", 3);
        REQUIRED_ROLES.put("/credit/order/list", 3);
        REQUIRED_ROLES.put("/credit/order/writeoff/apply", 3);
    }

    private static final String[] CREDIT_PREFIXES = {"/credit/order/", "/credit/material/"};

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("token");
        if (token == null || token.isEmpty()) {
            token = request.getHeader("X-Token");
        }
        if (token == null || token.isEmpty()) {
            token = request.getParameter("token");
        }

        if (token == null || token.isEmpty()) {
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.write(new ObjectMapper().writeValueAsString(R.getResultMap(401, "未登录")));
            out.flush();
            out.close();
            return false;
        }

        redisTemplate.setKeySerializer(new StringRedisSerializer());
        User user = (User) redisTemplate.opsForValue().get(token);
        if (user == null) {
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.write(new ObjectMapper().writeValueAsString(R.getResultMap(401, "登录已过期")));
            out.flush();
            out.close();
            return false;
        }

        String requestUri = request.getRequestURI();
        if (requestUri.contains("/BookManager")) {
            requestUri = requestUri.substring("/BookManager".length());
        }

        Integer requiredRole = REQUIRED_ROLES.get(requestUri);
        
        if (requiredRole == null) {
            for (String prefix : CREDIT_PREFIXES) {
                if (requestUri.startsWith(prefix)) {
                    requiredRole = 3;
                    break;
                }
            }
        }

        if (requiredRole != null) {
            int userRole = user.getRole() != null ? user.getRole() : 1;
            if (userRole != 1 && userRole != requiredRole) {
                response.setContentType("application/json;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.write(new ObjectMapper().writeValueAsString(R.getResultMap(403, "无权限访问")));
                out.flush();
                out.close();
                return false;
            }
        }

        return true;
    }
}