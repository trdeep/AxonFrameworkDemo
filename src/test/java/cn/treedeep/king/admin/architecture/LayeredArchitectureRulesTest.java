//package cn.treedeep.king.admin.architecture;
//
//import com.tngtech.archunit.core.domain.JavaClasses;
//import com.tngtech.archunit.core.importer.ClassFileImporter;
//import com.tngtech.archunit.library.Architectures;
//import org.junit.jupiter.api.Test;
//
//import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.*;
//import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
//
///**
// * DDD分层架构约束测试
// *
// * 验证代码符合DDD分层架构原则
// */
//public class LayeredArchitectureRulesTest {
//
//    private final JavaClasses classes = new ClassFileImporter()
//            .importPackages("cn.treedeep.king.admin");
//
//    /**
//     * 测试DDD分层架构约束
//     */
//    @Test
//    public void layeredArchitecture_shouldBeRespected() {
//        Architectures.LayeredArchitecture layeredArchitecture = layeredArchitecture()
//                .consideringAllDependencies()
//
//                // 定义各层
//                .layer("Interfaces").definedBy("..interfaces..")
//                .layer("Application").definedBy("..application..")
//                .layer("Domain").definedBy("..domain..")
//                .layer("Infrastructure").definedBy("..infrastructure..")
//                .layer("Shared").definedBy("..shared..")
//
//                // 定义层间访问规则
//                .whereLayer("Interfaces").mayNotBeAccessedByAnyLayer()
//                .whereLayer("Application").mayOnlyBeAccessedByLayers("Interfaces")
//                .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure", "Interfaces")
//                .whereLayer("Infrastructure").mayOnlyBeAccessedByLayers("Application", "Interfaces");
//
//        layeredArchitecture.check(classes);
//    }
//
//    /**
//     * 测试领域层纯净性 - 领域层不应依赖外层
//     */
//    @Test
//    public void domainLayer_shouldNotDependOnOuterLayers() {
//        noClasses().that().resideInAPackage("..domain..")
//                .should().dependOnClassesThat().resideInAnyPackage(
//                        "..interfaces..",
//                        "..application..",
//                        "..infrastructure..",
//                        "org.springframework.web..",
//                        "org.springframework.data..",
//                        "jakarta.persistence..")
//                .check(classes);
//    }
//
//    /**
//     * 测试接口层不应被其他层访问
//     */
//    @Test
//    public void interfacesLayer_shouldNotBeAccessedByOtherLayers() {
//        noClasses().that().resideOutsideOfPackage("..interfaces..")
//                .should().dependOnClassesThat().resideInAPackage("..interfaces..")
//                .check(classes);
//    }
//
//    /**
//     * 测试基础设施层只能被应用层和接口层访问
//     */
//    @Test
//    public void infrastructureLayer_shouldOnlyBeAccessedByApplicationAndInterfaces() {
//        classes().that().resideInAPackage("..infrastructure..")
//                .should().onlyBeAccessed().byClassesThat().resideInAnyPackage(
//                        "..infrastructure..",
//                        "..application..",
//                        "..interfaces..",
//                        "..shared..")
//                .check(classes);
//    }
//
//    /**
//     * 测试聚合根必须在domain.aggregate包中
//     */
//    @Test
//    public void aggregates_shouldBeInDomainAggregatePackage() {
//        classes().that().areAnnotatedWith("org.axonframework.spring.stereotype.Aggregate")
//                .should().resideInAPackage("..domain.aggregate..")
//                .check(classes);
//    }
//
//    /**
//     * 测试控制器必须在interfaces.web包中
//     */
//    @Test
//    public void controllers_shouldBeInInterfacesWebPackage() {
//        classes().that().areAnnotatedWith("org.springframework.web.bind.annotation.RestController")
//                .should().resideInAPackage("..interfaces.web..")
//                .check(classes);
//    }
//
//    /**
//     * 测试JPA实体必须在infrastructure.entity包中
//     */
//    @Test
//    public void jpaEntities_shouldBeInInfrastructureEntityPackage() {
//        classes().that().areAnnotatedWith("jakarta.persistence.Entity")
//                .should().resideInAPackage("..infrastructure.entity..")
//                .check(classes);
//    }
//
//    /**
//     * 测试仓储接口必须在infrastructure.repository包中
//     */
//    @Test
//    public void repositories_shouldBeInInfrastructureRepositoryPackage() {
//        classes().that().haveSimpleNameEndingWith("Repository")
//                .and().areInterfaces()
//                .should().resideInAPackage("..infrastructure.repository..")
//                .check(classes);
//    }
//
//    /**
//     * 测试投影必须在application.projection包中
//     */
//    @Test
//    public void projections_shouldBeInApplicationProjectionPackage() {
//        classes().that().haveSimpleNameEndingWith("Projection")
//                .should().resideInAPackage("..application.projection..")
//                .check(classes);
//    }
//}
