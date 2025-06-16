package dev.kood.match_me.configuration;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;

@Component
public class GraphQLErrorHandler extends DataFetcherExceptionResolverAdapter {
  @Override
  protected GraphQLError resolveToSingleError(Throwable exception, DataFetchingEnvironment environment) {
    // Customize the error handling logic here
    // For example, you can log the error or transform it into a specific
    // GraphQLError type
    return GraphqlErrorBuilder.newError(environment)
        .message(exception.getMessage())
        .errorType(ErrorType.BAD_REQUEST)
        .build();
  }
}
