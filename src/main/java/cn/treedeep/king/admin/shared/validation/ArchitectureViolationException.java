package cn.treedeep.king.admin.shared.validation;

/**
 * 架构违规异常
 * <p>
 * 当代码不符合架构约束时抛出此异常
 *
 * @author 树深
 * @since 1.0.0
 */
public class ArchitectureViolationException extends RuntimeException {

    public ArchitectureViolationException(String message) {
        super(message);
    }

    public ArchitectureViolationException(String message, Throwable cause) {
        super(message, cause);
    }
}
