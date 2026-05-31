package com.gym.interceptor;

import com.gym.common.JwtUtils;
import com.gym.common.UserHolder;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        String token = req.getHeader("token");
        if (token == null || token.isEmpty()) token = req.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) token = token.substring(7);

        if (token == null || token.isEmpty()) {
            write401(resp, "未登录");
            return false;
        }
        try {
            Claims claims = jwtUtils.parse(token);
            Long id = claims.get("id", Long.class);
            if (id == null) {
                Object o = claims.get("id");
                if (o != null) id = Long.valueOf(o.toString());
            }
            String username = claims.get("username", String.class);
            String role = claims.get("role", String.class);
            UserHolder.set(new UserHolder.LoginUser(id, username, role));
            return true;
        } catch (Exception e) {
            write401(resp, "token 无效或已过期");
            return false;
        }
    }

    private void write401(HttpServletResponse resp, String msg) throws Exception {
        resp.setStatus(401);
        resp.setContentType("application/json;charset=utf-8");
        resp.getOutputStream().write(("{\"code\":401,\"msg\":\"" + msg + "\"}").getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserHolder.clear();
    }
}
