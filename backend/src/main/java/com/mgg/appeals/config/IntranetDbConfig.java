package com.mgg.appeals.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
@EnableJpaRepositories(
        basePackages = "com.mgg.appeals.intranet",
        entityManagerFactoryRef = "intranetEntityManagerFactory",
        transactionManagerRef = "intranetTransactionManager"
)
public class IntranetDbConfig {
    @Bean
    @ConfigurationProperties("app.datasource.intranet")
    public DataSourceProperties intranetDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean
    public DataSource intranetDataSource() {
        return intranetDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean intranetEntityManagerFactory(
            EntityManagerFactoryBuilder builder
    ) {
        return builder
                .dataSource(intranetDataSource())
                .packages("com.mgg.appeals.intranet")
                .persistenceUnit("intranet")
                .properties(Map.of("hibernate.hbm2ddl.auto", "create-drop"))
                .build();
    }

    @Bean
    public PlatformTransactionManager intranetTransactionManager(
            @Qualifier("intranetEntityManagerFactory") EntityManagerFactory entityManagerFactory
    ) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
