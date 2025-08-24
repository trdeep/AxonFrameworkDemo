package cn.treedeep.king.admin.module.account.infrastructure.config;

import cn.treedeep.king.admin.module.account.domain.aggregate.Account;
import org.axonframework.common.caching.Cache;
import org.axonframework.common.caching.WeakReferenceCache;
import org.axonframework.common.jdbc.PersistenceExceptionResolver;
import org.axonframework.common.jpa.EntityManagerProvider;
import org.axonframework.common.transaction.TransactionManager;
import org.axonframework.eventsourcing.*;
import org.axonframework.eventsourcing.eventstore.EventStorageEngine;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.eventsourcing.eventstore.jpa.JpaEventStorageEngine;
import org.axonframework.messaging.annotation.ParameterResolverFactory;
import org.axonframework.modelling.command.Repository;
import org.axonframework.serialization.Serializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

@Configuration
public class AccountConfig {

    /**
     * 配置账户聚合缓存
     */
    @Bean
    public Cache accountCache() {
        return new WeakReferenceCache();
    }

    /**
     * 配置账户聚合仓储
     */
    @Bean
    public Repository<Account> accountRepository(EventStore eventStore,
                                                 Cache accountCache,
                                                 SnapshotTriggerDefinition accountSnapshotTrigger,
                                                 ParameterResolverFactory parameterResolverFactory) {
        return EventSourcingRepository.builder(Account.class)
                .eventStore(eventStore)
                .cache(accountCache)
                .snapshotTriggerDefinition(accountSnapshotTrigger)
                .parameterResolverFactory(parameterResolverFactory)
                .build();
    }


    @Bean("accountSnapshotTrigger")
    public SnapshotTriggerDefinition accountSnapshotTrigger(Snapshotter snapshotter) {
        return new EventCountSnapshotTriggerDefinition(snapshotter, 3);
    }

}
