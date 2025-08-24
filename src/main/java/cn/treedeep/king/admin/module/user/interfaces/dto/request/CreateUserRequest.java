package cn.treedeep.king.admin.module.user.interfaces.dto.request;

import cn.treedeep.king.admin.module.user.domain.aggregate.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * 创建用户请求DTO
 */
public record CreateUserRequest(
        
        @NotBlank(message = "用户名不能为空")
        @Pattern(regexp = "^[a-zA-Z0-9_]{3,20}$", message = "用户名格式不正确，只能包含字母、数字和下划线，长度3-20位")
        String username,
        
        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式不正确")
        String email,
        
        @NotBlank(message = "密码不能为空")
        String password,
        
        @NotBlank(message = "姓名不能为空")
        String fullName,
        
        @NotNull(message = "用户角色不能为空")
        UserRole role
) {
}