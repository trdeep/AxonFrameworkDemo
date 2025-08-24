package cn.treedeep.king.admin.module.user.domain.exception;

import cn.treedeep.king.admin.shared.exception.BusinessException;

/**
 * 用户业务异常
 */
public class UserBusinessException extends BusinessException {

    public UserBusinessException(String message) {
        super("USER_ERROR", message);
    }

    public UserBusinessException(String errorCode, String message) {
        super(errorCode, message);
    }

    public UserBusinessException(String message, Throwable cause) {
        super("USER_ERROR", message, cause);
    }

    public UserBusinessException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}