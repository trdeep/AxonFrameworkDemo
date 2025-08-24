package cn.treedeep.king.admin.shared.config;

import org.axonframework.commandhandling.CommandBus;
import org.axonframework.commandhandling.SimpleCommandBus;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.commandhandling.gateway.DefaultCommandGateway;
import org.axonframework.common.transaction.TransactionManager;
import org.axonframework.queryhandling.DefaultQueryGateway;
import org.axonframework.queryhandling.QueryBus;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SimpleQueryBus;
import org.axonframework.spring.messaging.unitofwork.SpringTransactionManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.transaction.PlatformTransactionManager;

/**
 * Axon Framework 全局配置
 *
 * 配置 CQRS 和事件溯源的核心组件
 */
@Configuration
public class AxonConfig {

    /**
     * 配置命令网关
     */
    @Bean
    public CommandGateway commandGateway(CommandBus commandBus) {
        return DefaultCommandGateway.builder()
                .commandBus(commandBus)
                .build();
    }

    /**
     * 配置查询网关
     */
    @Bean
    public QueryGateway queryGateway(QueryBus queryBus) {
        return DefaultQueryGateway.builder()
                .queryBus(queryBus)
                .build();
    }

    /**
     * 配置命令总线
     */
    @Bean
    public CommandBus commandBus() {
        return SimpleCommandBus.builder().build();
    }

    /**
     * 配置查询总线
     */
    @Bean
    public QueryBus queryBus() {
        return SimpleQueryBus.builder().build();
    }

    /**
     * 配置 Axon 事务管理
     */
    @Bean
    public TransactionManager axonTransactionManager(PlatformTransactionManager transactionManager) {
        return new SpringTransactionManager(transactionManager);
    }

}
