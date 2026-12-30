package com.example.springgraphql;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.autoconfigure.GraphQlSourceBuilderCustomizer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.graphql.execution.GraphQlSource;
import org.springframework.graphql.execution.SchemaReport;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class SpringGraphqlApplicationTests {

    @Test
    void schemaMatchesControllerMappings(@Autowired SchemaInspection inspection) {
        SchemaReport report = inspection.report;
        assertThat(report).isNotNull();
        assertThat(report.unmappedFields()).isEmpty();
        assertThat(report.unmappedArguments()).isEmpty();
        assertThat(report.unmappedRegistrations()).isEmpty();
        assertThat(report.fieldNullnessErrors()).isEmpty();
        assertThat(report.argumentNullnessErrors()).isEmpty();
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class SchemaInspection implements GraphQlSourceBuilderCustomizer {
        private SchemaReport report;

        @Override
        public void customize(GraphQlSource.SchemaResourceBuilder builder) {
            builder.inspectSchemaMappings(report -> this.report = report);
        }
    }
}
