package com.mgg.appeals.config;

import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.Map;

@Configuration
@EnableJpaRepositories(
        basePackages = "com.mgg.appeals.internet",
        entityManagerFactoryRef = "internetEntityManagerFactory",
        transactionManagerRef = "internetTransactionManager"
)
public class InternetDbConfig {
    @Primary
    @Bean
    @ConfigurationProperties("app.datasource.internet")
    public DataSourceProperties internetDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean
    public DataSource internetDataSource() {
        return internetDataSourceProperties().initializeDataSourceBuilder().build();
    }

    @Primary
    @Bean
    public LocalContainerEntityManagerFactoryBean internetEntityManagerFactory(
            EntityManagerFactoryBuilder builder
    ) {
        return builder
                .dataSource(internetDataSource())
                .packages("com.mgg.appeals.internet")
                .persistenceUnit("internet")
                .properties(Map.of("hibernate.hbm2ddl.auto", "create-drop"))
                .build();
    }

    @Primary
    @Bean
    public PlatformTransactionManager internetTransactionManager(
            @Qualifier("internetEntityManagerFactory") EntityManagerFactory entityManagerFactory
    ) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
