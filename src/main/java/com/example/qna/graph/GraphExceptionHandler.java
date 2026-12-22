package com.example.qna.graph;

import com.example.qna.exception.ForbiddenException;
import com.example.qna.exception.NotFoundException;
import com.example.qna.exception.UnauthenticatedException;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import jakarta.validation.ConstraintViolationException;
import org.springframework.graphql.data.method.annotation.GraphQlExceptionHandler;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.web.bind.annotation.ControllerAdvice;

// GraphQL 은 실패해도 상태 코드가 200 입니다. 무엇이 어디에서 잘못됐는지는 답의 errors 에 적습니다.
@ControllerAdvice
public class GraphExceptionHandler {

    @GraphQlExceptionHandler
    public GraphQLError handle(UnauthenticatedException e, DataFetchingEnvironment env) {
        return error(env, ErrorType.UNAUTHORIZED, e.getMessage());
    }

    @GraphQlExceptionHandler
    public GraphQLError handle(ForbiddenException e, DataFetchingEnvironment env) {
        return error(env, ErrorType.FORBIDDEN, e.getMessage());
    }

    @GraphQlExceptionHandler
    public GraphQLError handle(NotFoundException e, DataFetchingEnvironment env) {
        return error(env, ErrorType.NOT_FOUND, e.getMessage());
    }

    // @NotBlank 같은 검사에 걸린 경우입니다.
    @GraphQlExceptionHandler
    public GraphQLError handle(ConstraintViolationException e, DataFetchingEnvironment env) {
        return error(env, ErrorType.BAD_REQUEST, e.getConstraintViolations().iterator().next().getMessage());
    }

    // env 에는 지금 채우던 필드가 들어 있습니다. 답의 path 에 그 필드 이름이 적힙니다.
    private GraphQLError error(DataFetchingEnvironment env, ErrorType type, String message) {
        return GraphqlErrorBuilder.newError(env).errorType(type).message(message).build();
    }
}
