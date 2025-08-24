package cn.treedeep.king.admin.shared.validation;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.library.Architectures;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

/**
 * KingAdmin 架构校验器
 * <p>
 * 基于DDD设计原则和Axon Framework的架构校验器，在系统启动时自动校验代码结构：
 * <ul>
 * <li>DDD分层架构约束</li>
 * <li>Axon Framework CQRS模式约束</li>
 * <li>领域驱动设计模式约束</li>
 * <li>包依赖关系和循环依赖检测</li>
 * </ul>
 *
 * @author 树深
 * @since 1.0.0
 */
@Component("kingAdminArchitectureValidator")
public final class KingAdminArchitectureValidator {

    private static final Logger log = LoggerFactory.getLogger(KingAdminArchitectureValidator.class);

    private final ArchitectureValidationProperties properties;

    public KingAdminArchitectureValidator(ArchitectureValidationProperties properties) {
        this.properties = properties;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void validateArchitecture() {
        if (!properties.isEnabled()) {
            log.warn("⚠️ KingAdmin架构校验已禁用！");
            return;
        }

        log.info("🚀 开始执行KingAdmin架构校验...");
        log.info("📦 基础包路径: {}", properties.getBasePackage());

        try {
            JavaClasses importedClasses = loadClasses();

            // 按照重要性顺序执行验证
            validateLayeredArchitecture(importedClasses);
            validateDomainDrivenDesignRules(importedClasses);
            validateAxonFrameworkRules(importedClasses);
            validatePackageDependencies(importedClasses);

            System.out.println();
            log.info("✅ KingAdmin架构校验通过 - 代码结构符合DDD和Axon Framework规范");
        } catch (Exception e) {
            log.error("❌ KingAdmin架构校验失败: {}", e.getMessage());
            if (properties.isVerboseLogging()) {
                log.error("详细错误信息:", e);
            }
            if (properties.isFailOnViolation()) {
                throw new ArchitectureViolationException("KingAdmin架构验证失败，代码结构不符合规范", e);
            }
        }
    }

    /**
     * 加载需要验证的类
     */
    private JavaClasses loadClasses() {
        if (properties.isVerboseLogging()) {
            log.debug("🔍 加载类文件进行架构分析...");
        }

        return new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_JARS)
                .withImportOption(createIgnoredPackagesImportOption())
                .importPackages(properties.getBasePackage());
    }

    /**
     * 验证DDD分层架构约束
     */
    private void validateLayeredArchitecture(JavaClasses classes) {
        if (properties.isVerboseLogging()) {
            log.debug("🏗️ 校验DDD分层架构约束...");
        }

        // DDD分层架构规则
        Architectures.LayeredArchitecture layeredArchitecture = layeredArchitecture()
                .consideringAllDependencies()

                // 定义各层
                .layer("Interfaces").definedBy("..interfaces..")
                .layer("Application").definedBy("..application..")
                .layer("Domain").definedBy("..domain..")
                .layer("Infrastructure").definedBy("..infrastructure..")
                .layer("Shared").definedBy("..shared..")

                // 定义层间访问规则
                .whereLayer("Interfaces").mayNotBeAccessedByAnyLayer()
                .whereLayer("Application").mayOnlyBeAccessedByLayers("Interfaces")
                .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure", "Interfaces")
                .whereLayer("Infrastructure").mayOnlyBeAccessedByLayers("Application", "Interfaces");
        ;

        layeredArchitecture.check(classes);

        // 领域层纯净性 - 领域层不应依赖外层
        noClasses().that().resideInAPackage("..domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "..interfaces..",
                        "..application..",
                        "..infrastructure..",
                        "org.springframework.web..",
                        "org.springframework.data..",
                        "jakarta.persistence..")
                .because("领域层不应该依赖外层技术实现")
                .allowEmptyShould(true)
                .check(classes);

        // 接口层不应被其他层访问
        noClasses().that().resideOutsideOfPackage("..interfaces..")
                .should().dependOnClassesThat().resideInAPackage("..interfaces..")
                .because("接口层不应被其他层访问")
                .allowEmptyShould(true)
                .check(classes);

        // 基础设施层只能被应用层和接口层访问
        classes().that().resideInAPackage("..infrastructure..")
                .should().onlyBeAccessed().byClassesThat().resideInAnyPackage(
                        "..infrastructure..",
                        "..application..",
                        "..interfaces..",
                        "..shared..")
                .because("基础设施层只能被特定层访问")
                .allowEmptyShould(true)
                .check(classes);
    }

    /**
     * 验证DDD设计模式约束
     */
    private void validateDomainDrivenDesignRules(JavaClasses classes) {
        if (properties.isVerboseLogging()) {
            log.debug("🎯 校验DDD设计模式约束...");
        }

        // 聚合根必须在domain.aggregate包中
        classes().that().areAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
                .should().resideInAPackage("..domain.aggregate..")
                .because("聚合根必须在domain.aggregate包中")
                .allowEmptyShould(true)
                .check(classes);

        // 控制器必须在interfaces.web包中
        classes().that().areAnnotatedWith("org.springframework.web.bind.annotation.RestController")
                .should().resideInAPackage("..interfaces.web..")
                .because("REST控制器必须在interfaces.web包中")
                .allowEmptyShould(true)
                .check(classes);

        // JPA实体必须在entity包中
        classes().that().areAnnotatedWith("jakarta.persistence.Entity")
                .should().resideInAPackage("..entity..")
                .because("JPA实体必须在entity包中")
                .allowEmptyShould(true)
                .check(classes);

        // 仓储接口必须在repository包中
        classes().that().haveSimpleNameEndingWith("Repository")
                .and().areInterfaces()
                .should().resideInAPackage("..repository..")
                .because("仓储接口必须在repository包中")
                .allowEmptyShould(true)
                .check(classes);

        // 投影必须在projection包中
        classes().that().haveSimpleNameEndingWith("Projection")
                .should().resideInAPackage("..projection..")
                .because("投影必须在projection包中")
                .allowEmptyShould(true)
                .check(classes);

        // 异常类必须继承BusinessException
        classes().that().resideInAPackage("..exception..")
                .and().haveSimpleNameEndingWith("Exception")
                .and().areNotAssignableFrom("cn.treedeep.king.admin.shared.common.ArchitectureViolationException")
                .should().beAssignableTo("cn.treedeep.king.admin.shared.exception.BusinessException")
                .because("业务异常类必须继承BusinessException")
                .allowEmptyShould(true)
                .check(classes);

        // 领域服务类命名规范
        classes().that().resideInAPackage("..domain.service..")
                .should().haveSimpleNameEndingWith("DomainService")
                .orShould().haveSimpleNameEndingWith("Service")
                .because("领域服务应该以DomainService或Service结尾")
                .allowEmptyShould(true)
                .check(classes);

        // 应用服务类命名规范
        classes().that().resideInAPackage("..application.service..")
                .should().haveSimpleNameEndingWith("ApplicationService")
                .orShould().haveSimpleNameEndingWith("Service")
                .because("应用服务应该以ApplicationService或Service结尾")
                .allowEmptyShould(true)
                .check(classes);
    }

    /**
     * 验证Axon Framework CQRS模式约束
     */
    private void validateAxonFrameworkRules(JavaClasses classes) {
        if (properties.isVerboseLogging()) {
            log.debug("⚡️校验 Axon Framework CQRS模式约束...");
        }

        // 聚合根必须有@Aggregate注解
        classes().that().resideInAPackage("..aggregate..")
                .and().areNotEnums()
                .should().beAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
                .because("聚合根必须有@Aggregate注解")
                .allowEmptyShould(true)
                .check(classes);

        // 聚合根必须有@AggregateIdentifier字段
        fields().that().areAnnotatedWith("org.axonframework.modelling.command.AggregateIdentifier")
                .should().beDeclaredInClassesThat().areAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
                .because("聚合根必须有@AggregateIdentifier字段")
                .allowEmptyShould(true)
                .check(classes);

        // 命令处理器必须在聚合根中
        methods().that().areAnnotatedWith("org.axonframework.commandhandling.CommandHandler")
                .should().beDeclaredInClassesThat().areAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
                .because("命令处理器必须在聚合根中")
                .allowEmptyShould(true)
                .check(classes);

        // 事件溯源处理器必须在聚合根中
        methods().that().areAnnotatedWith("org.axonframework.eventsourcing.EventSourcingHandler")
                .should().beDeclaredInClassesThat().areAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
                .because("事件溯源处理器必须在聚合根中")
                .allowEmptyShould(true)
                .check(classes);

        // 命令应该是不可变的record或final类
        classes().that().resideInAPackage("..command..")
                .should().beRecords()
                .orShould().haveOnlyFinalFields()
                .because("命令应该是不可变的")
                .allowEmptyShould(true)
                .check(classes);

        // 事件应该是不可变的record或final类
        classes().that().resideInAPackage("..event..")
                .should().beRecords()
                .orShould().haveOnlyFinalFields()
                .because("事件应该是不可变的")
                .allowEmptyShould(true)
                .check(classes);

        // 查询应该是不可变的record或final类
        classes().that().resideInAPackage("..query..")
                .should().beRecords()
                .orShould().haveOnlyFinalFields()
                .because("查询应该是不可变的")
                .allowEmptyShould(true)
                .check(classes);

        // 命令必须有@TargetAggregateIdentifier注解的字段
        fields().that().areAnnotatedWith("org.axonframework.modelling.command.TargetAggregateIdentifier")
                .should().beDeclaredInClassesThat().resideInAPackage("..command..")
                .because("命令必须有@TargetAggregateIdentifier注解的字段")
                .allowEmptyShould(true)
                .check(classes);

        // 投影类必须有@Component注解
        classes().that().haveSimpleNameEndingWith("Projection")
                .should().beAnnotatedWith("org.springframework.stereotype.Component")
                .because("投影类必须有@Component注解")
                .allowEmptyShould(true)
                .check(classes);

        // 事件处理器方法必须在投影类中
        methods().that().areAnnotatedWith("org.axonframework.eventhandling.EventHandler")
                .should().beDeclaredInClassesThat().haveSimpleNameEndingWith("Projection")
                .because("事件处理器方法必须在投影类中")
                .allowEmptyShould(true)
                .check(classes);

        // 查询处理器方法必须在投影类中
        methods().that().areAnnotatedWith("org.axonframework.queryhandling.QueryHandler")
                .should().beDeclaredInClassesThat().haveSimpleNameEndingWith("Projection")
                .because("查询处理器方法必须在投影类中")
                .allowEmptyShould(true)
                .check(classes);

        // 控制器应该有正确的REST注解
        classes().that().haveSimpleNameEndingWith("Controller")
                .should().beAnnotatedWith("org.springframework.web.bind.annotation.RestController")
                .because("控制器应该有@RestController注解")
                .allowEmptyShould(true)
                .check(classes);

        // JPA实体应该有@Entity注解
        classes().that().resideInAPackage("..entity..")
                .and().areNotEnums()
                .and().areNotInterfaces()
                .should().beAnnotatedWith("jakarta.persistence.Entity")
                .because("JPA实体应该有@Entity注解")
                .allowEmptyShould(true)
                .check(classes);

        // 仓储接口应该继承JpaRepository
        classes().that().haveSimpleNameEndingWith("Repository")
                .and().areInterfaces()
                .should().beAssignableTo("org.springframework.data.jpa.repository.JpaRepository")
                .because("仓储接口应该继承JpaRepository")
                .allowEmptyShould(true)
                .check(classes);
    }

    /**
     * 验证包依赖关系 - 避免循环依赖
     */
    private void validatePackageDependencies(JavaClasses classes) {
        if (properties.isVerboseLogging()) {
            log.debug("🔄 校验包依赖关系...");
        }

        slices().matching(properties.getBasePackage() + ".(*)..")
                .should().beFreeOfCycles()
                .because("包之间不应该存在循环依赖")
                .allowEmptyShould(true)
                .check(classes);
    }

    /**
     * 创建忽略包的导入选项
     */
    private ImportOption createIgnoredPackagesImportOption() {
        return location -> {
            String locationPath = location.toString();
            String path = location.asURI().getPath();

            // 忽略所有 package-info.class 文件
            if (path.endsWith("package-info.class")) {
                return false;
            }

            String[] ignoredPackages = properties.getIgnoredPackages();
            if (ignoredPackages == null) {
                return true;
            }

            // 检查是否匹配任何忽略的包模式
            for (String ignoredPackage : ignoredPackages) {
                if (matchesPackagePattern(locationPath, ignoredPackage)) {
                    if (properties.isVerboseLogging() && properties.isLogShowIgnoredClass()) {
                        log.debug("忽略：{} -> {}", path.substring(path.lastIndexOf("/") + 1), ignoredPackage);
                    }
                    return false;
                }
            }

            return true;
        };
    }

    /**
     * 检查路径是否匹配包模式
     */
    private boolean matchesPackagePattern(String locationPath, String pattern) {
        String packagePath = locationPath.replace("/", ".").replace("\\", ".");

        if (!pattern.contains("..") && !pattern.contains("*")) {
            return packagePath.contains(pattern + ".") || packagePath.contains("." + pattern + ".")
                    || packagePath.endsWith("." + pattern) || packagePath.equals(pattern);
        }

        String regex = pattern
                .replace(".", "\\.")
                .replace("\\.\\.", ".*")
                .replace("*", "[^.]*");

        return packagePath.matches(".*" + regex + ".*");
    }
}
