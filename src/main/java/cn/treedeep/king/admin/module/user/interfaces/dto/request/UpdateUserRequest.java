package cn.treedeep.king.admin.module.user.interfaces.dto.request;

import jakarta.validation.constraints.Email;

/**
 * 更新用户请求DTO
 */
public record UpdateUserRequest(
        
        @Email(message = "邮箱格式不正确")
        String email,
        
        String fullName
) {
}