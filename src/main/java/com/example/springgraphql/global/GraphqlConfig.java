package com.example.springgraphql.global;

import graphql.scalars.ExtendedScalars;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;

@Configuration(proxyBeanMethods = false)
public class GraphqlConfig {

    @Bean
    RuntimeWiringConfigurer longScalar() {
        return wiring -> wiring.scalar(ExtendedScalars.GraphQLLong);
    }
}
