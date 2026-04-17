package com.lecture.auth.feign;

import com.lecture.common.result.R;
import com.lecture.auth.dto.UserInfoVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户服务Feign客户端
 */
@FeignClient(name = "lecture-user", path = "/api/v1")
public interface UserFeignClient {

    /**
     * 根据用户名查询用户
     */
    @GetMapping("/users/username/{username}")
    R<Map<String, Object>> getUserByUsername(@PathVariable("username") String username);

    /**
     * 根据手机号查询用户
     */
    @GetMapping("/users/phone/{phone}")
    R<Map<String, Object>> getUserByPhone(@PathVariable("phone") String phone);

    /**
     * 获取用户详情
     */
    @GetMapping("/users/{id}")
    R<Map<String, Object>> getUserById(@PathVariable("id") Long id);

    /**
     * 创建用户
     */
    @PostMapping("/users")
    R<Map<String, Object>> createUser(@RequestBody Map<String, Object> user);

    /**
     * 更新用户密码
     */
    @PutMapping("/users/{id}/reset-password")
    R<Void> updatePassword(@PathVariable("id") Long id, @RequestParam("newPassword") String newPassword);

    /**
     * 获取用户权限
     */
    @GetMapping("/users/{id}/permissions")
    R<List<Map<String, Object>>> getUserPermissions(@PathVariable("id") Long id);

    /**
     * 获取用户角色
     */
    @GetMapping("/users/{id}/roles")
    R<List<Map<String, Object>>> getUserRoles(@PathVariable("id") Long id);

    /**
     * 记录登录信息
     */
    @PostMapping("/users/{id}/record-login")
    R<Void> recordLogin(@PathVariable("id") Long id, @RequestParam("ip") String ip);
}
