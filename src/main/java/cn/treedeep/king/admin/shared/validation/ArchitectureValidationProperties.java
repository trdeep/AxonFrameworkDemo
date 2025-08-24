package cn.treedeep.king.admin.shared.validation;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 架构验证配置属性
 * <p>
 * 配置架构验证的相关参数，包括启用状态、基础包路径、忽略包等
 *
 * @author 树深
 * @since 1.0.0
 */
@Component
@ConfigurationProperties(prefix = "king.admin.architecture.validation")
public class ArchitectureValidationProperties {

    /**
     * 是否启用架构验证
     */
    private boolean enabled = true;

    /**
     * 是否启用详细日志
     */
    private boolean verboseLogging = false;

    /**
     * 验证失败时是否抛出异常
     */
    private boolean failOnViolation = true;

    /**
     * 是否显示被忽略的类信息
     */
    private boolean logShowIgnoredClass = false;

    /**
     * 基础包路径
     */
    private String basePackage = "cn.treedeep.king.admin";

    /**
     * 忽略的包模式
     */
    private String[] ignoredPackages = {
            "..test..",
            "..mock..",
            "..config..",
            "..shared.common.."
    };

    /**
     * 分层架构配置
     */
    private final Layers layers = new Layers();

    public static class Layers {
        private String domain = "..domain..";
        private String application = "..application..";
        private String infrastructure = "..infrastructure..";
        private String interfaces = "..interfaces..";
        private String presentation = "..controller..";
        private String shared = "..shared..";
        private String antiCorruption = "..infrastructure..acl..";

        // Getters and Setters
        public String getDomain() {
            return domain;
        }

        public void setDomain(String domain) {
            this.domain = domain;
        }

        public String getApplication() {
            return application;
        }

        public void setApplication(String application) {
            this.application = application;
        }

        public String getInfrastructure() {
            return infrastructure;
        }

        public void setInfrastructure(String infrastructure) {
            this.infrastructure = infrastructure;
        }

        public String getInterfaces() {
            return interfaces;
        }

        public void setInterfaces(String interfaces) {
            this.interfaces = interfaces;
        }

        public String getPresentation() {
            return presentation;
        }

        public void setPresentation(String presentation) {
            this.presentation = presentation;
        }

        public String getShared() {
            return shared;
        }

        public void setShared(String shared) {
            this.shared = shared;
        }

        public String getAntiCorruption() {
            return antiCorruption;
        }

        public void setAntiCorruption(String antiCorruption) {
            this.antiCorruption = antiCorruption;
        }
    }

    // Getters and Setters
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isVerboseLogging() {
        return verboseLogging;
    }

    public void setVerboseLogging(boolean verboseLogging) {
        this.verboseLogging = verboseLogging;
    }

    public boolean isFailOnViolation() {
        return failOnViolation;
    }

    public void setFailOnViolation(boolean failOnViolation) {
        this.failOnViolation = failOnViolation;
    }

    public boolean isLogShowIgnoredClass() {
        return logShowIgnoredClass;
    }

    public void setLogShowIgnoredClass(boolean logShowIgnoredClass) {
        this.logShowIgnoredClass = logShowIgnoredClass;
    }

    public String getBasePackage() {
        return basePackage;
    }

    public void setBasePackage(String basePackage) {
        this.basePackage = basePackage;
    }

    public String[] getIgnoredPackages() {
        return ignoredPackages;
    }

    public void setIgnoredPackages(String[] ignoredPackages) {
        this.ignoredPackages = ignoredPackages;
    }

    public Layers getLayers() {
        return layers;
    }
}
