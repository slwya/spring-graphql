package com.example.springgraphql.global.handler;

import com.example.springgraphql.domain.product.exception.ProductNotFoundException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolationException;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.util.List;
import java.util.Map;

@ControllerAdvice
public class GraphQlErrorAdvice {

    @GraphQlExceptionHandler
    GraphQLError handleProductNotFound(ProductNotFoundException exception, DataFetchingEnvironment environment) {
        return badRequest(environment, exception.getMessage());
    }

    @GraphQlExceptionHandler
    List<GraphQLError> handleValidation(ConstraintViolationException exception, DataFetchingEnvironment environment) {
        return exception.getConstraintViolations().stream()
                .map(violation -> badRequest(environment, violation.getMessage()))
                .toList();
    }

    private GraphQLError badRequest(DataFetchingEnvironment environment, String message) {
        return GraphqlErrorBuilder.newError(environment)
                .errorType(ErrorType.BAD_REQUEST)
                .message(message)
                .extensions(Map.of(
                        "status", HttpStatus.BAD_REQUEST.value(),
                        "exceptionMessage", ErrorType.BAD_REQUEST.name()))
                .build();
    }
}
