//package cn.treedeep.king.admin.architecture;
//
//import com.tngtech.archunit.core.domain.JavaClasses;
//import com.tngtech.archunit.core.importer.ClassFileImporter;
//import org.junit.jupiter.api.Test;
//
//import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
//
///**
// * DDD模式约束测试
// *
// * 验证代码符合DDD设计模式和CQRS架构模式
// */
//public class DomainDrivenDesignRulesTest {
//
//    private final JavaClasses classes = new ClassFileImporter()
//            .importPackages("cn.treedeep.king.admin");
//
//    /**
//     * 测试聚合根必须有@Aggregate注解
//     */
//    @Test
//    public void aggregates_shouldHaveAggregateAnnotation() {
//        classes().that().resideInAPackage("..domain.aggregate..")
//                .and().areNotEnums()
//                .should().beAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
//                .check(classes);
//    }
//
//    /**
//     * 测试聚合根必须有@AggregateIdentifier字段
//     */
//    @Test
//    public void aggregates_shouldHaveAggregateIdentifier() {
//        fields().that().areAnnotatedWith("org.axonframework.modelling.command.AggregateIdentifier")
//                .should().beDeclaredInClassesThat().areAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
//                .check(classes);
//    }
//
//    /**
//     * 测试命令处理器必须在聚合根中
//     */
//    @Test
//    public void commandHandlers_shouldBeInAggregates() {
//        methods().that().areAnnotatedWith("org.axonframework.commandhandling.CommandHandler")
//                .should().beDeclaredInClassesThat().areAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
//                .check(classes);
//    }
//
//    /**
//     * 测试事件溯源处理器必须在聚合根中
//     */
//    @Test
//    public void eventSourcingHandlers_shouldBeInAggregates() {
//        methods().that().areAnnotatedWith("org.axonframework.eventsourcing.EventSourcingHandler")
//                .should().beDeclaredInClassesThat().areAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
//                .check(classes);
//    }
//
//    /**
//     * 测试命令应该是不可变的record或final类
//     */
//    @Test
//    public void commands_shouldBeImmutable() {
//        classes().that().resideInAPackage("..domain.command..")
//                .should().beRecords()
//                .orShould().haveOnlyFinalFields()
//                .check(classes);
//    }
//
//    /**
//     * 测试事件应该是不可变的record或final类
//     */
//    @Test
//    public void events_shouldBeImmutable() {
//        classes().that().resideInAPackage("..domain.event..")
//                .should().beRecords()
//                .orShould().haveOnlyFinalFields()
//                .check(classes);
//    }
//
//    /**
//     * 测试查询应该是不可变的record或final类
//     */
//    @Test
//    public void queries_shouldBeImmutable() {
//        classes().that().resideInAPackage("..domain.query..")
//                .should().beRecords()
//                .orShould().haveOnlyFinalFields()
//                .check(classes);
//    }
//
//    /**
//     * 测试命令必须有@TargetAggregateIdentifier注解的字段
//     */
//    @Test
//    public void commands_shouldHaveTargetAggregateIdentifier() {
//        fields().that().areAnnotatedWith("org.axonframework.modelling.command.TargetAggregateIdentifier")
//                .should().beDeclaredInClassesThat().resideInAPackage("..domain.command..")
//                .check(classes);
//    }
//
//    /**
//     * 测试投影类必须有@Component注解
//     */
//    @Test
//    public void projections_shouldBeComponents() {
//        classes().that().haveSimpleNameEndingWith("Projection")
//                .should().beAnnotatedWith("org.springframework.stereotype.Component")
//                .check(classes);
//    }
//
//    /**
//     * 测试事件处理器方法必须在投影类中
//     */
//    @Test
//    public void eventHandlers_shouldBeInProjections() {
//        methods().that().areAnnotatedWith("org.axonframework.eventhandling.EventHandler")
//                .should().beDeclaredInClassesThat().haveSimpleNameEndingWith("Projection")
//                .check(classes);
//    }
//
//    /**
//     * 测试查询处理器方法必须在投影类中
//     */
//    @Test
//    public void queryHandlers_shouldBeInProjections() {
//        methods().that().areAnnotatedWith("org.axonframework.queryhandling.QueryHandler")
//                .should().beDeclaredInClassesThat().haveSimpleNameEndingWith("Projection")
//                .check(classes);
//    }
//
//    /**
//     * 测试控制器应该有正确的REST注解
//     */
//    @Test
//    public void controllers_shouldHaveRestControllerAnnotation() {
//        classes().that().haveSimpleNameEndingWith("Controller")
//                .should().beAnnotatedWith("org.springframework.web.bind.annotation.RestController")
//                .check(classes);
//    }
//
//    /**
//     * 测试JPA实体应该有@Entity注解
//     */
//    @Test
//    public void jpaEntities_shouldHaveEntityAnnotation() {
//        classes().that().resideInAPackage("..infrastructure.entity..")
//                .and().areNotEnums()
//                .should().beAnnotatedWith("jakarta.persistence.Entity")
//                .check(classes);
//    }
//
//    /**
//     * 测试仓储接口应该继承JpaRepository
//     */
//    @Test
//    public void repositories_shouldExtendJpaRepository() {
//        classes().that().haveSimpleNameEndingWith("Repository")
//                .and().areInterfaces()
//                .should().beAssignableTo("org.springframework.data.jpa.repository.JpaRepository")
//                .check(classes);
//    }
//
//    /**
//     * 测试异常类必须继承BusinessException
//     */
//    @Test
//    public void businessExceptions_shouldExtendBusinessException() {
//        classes().that().resideInAPackage("..domain.exception..")
//                .and().haveSimpleNameEndingWith("Exception")
//                .should().beAssignableTo("cn.treedeep.king.admin.shared.exception.BusinessException")
//                .check(classes);
//    }
//
//    /**
//     * 测试领域服务类命名规范
//     */
//    @Test
//    public void domainServices_shouldHaveCorrectNaming() {
//        classes().that().resideInAPackage("..domain.service..")
//                .should().haveSimpleNameEndingWith("DomainService")
//                .orShould().haveSimpleNameEndingWith("Service")
//                .check(classes);
//    }
//
//    /**
//     * 测试应用服务类命名规范
//     */
//    @Test
//    public void applicationServices_shouldHaveCorrectNaming() {
//        classes().that().resideInAPackage("..application.service..")
//                .should().haveSimpleNameEndingWith("ApplicationService")
//                .orShould().haveSimpleNameEndingWith("Service")
//                .check(classes);
//    }
//}
