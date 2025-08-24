package cn.treedeep.king.admin.module.user.infrastructure.config;

import cn.treedeep.king.admin.module.user.domain.aggregate.User;
import org.axonframework.common.caching.Cache;
import org.axonframework.common.caching.WeakReferenceCache;
import org.axonframework.eventsourcing.EventSourcingRepository;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.annotation.ParameterResolverFactory;
import org.axonframework.modelling.command.Repository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfig {

    /**
     * 配置用户聚合缓存
     */
    @Bean
    public Cache userCache() {
        return new WeakReferenceCache();
    }

    /**
     * 配置用户聚合仓储
     */
    @Bean
    public Repository<User> userRepository(EventStore eventStore,
                                           Cache userCache,
                                           ParameterResolverFactory parameterResolverFactory) {
        return EventSourcingRepository.builder(User.class)
                .eventStore(eventStore)
                .cache(userCache)
                .parameterResolverFactory(parameterResolverFactory)
                .build();
    }
}
