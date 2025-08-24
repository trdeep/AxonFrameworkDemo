package cn.treedeep.king.admin.module.user.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * 修改密码请求DTO
 */
public record ChangePasswordRequest(
        
        @NotBlank(message = "新密码不能为空")
        String newPassword
) {
}