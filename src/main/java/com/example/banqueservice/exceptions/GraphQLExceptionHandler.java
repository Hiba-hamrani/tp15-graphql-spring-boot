package com.example.banqueservice.exceptions;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.stereotype.Component;

/**
 * Transforme les exceptions levées dans les contrôleurs GraphQL en erreurs lisibles.
 * <p>
 * Amélioration de l'énoncé : au lieu d'un GraphQLError anonyme avec
 * locations = null et errorType = null, on utilise {@link GraphqlErrorBuilder#newError(DataFetchingEnvironment)}
 * qui remplit automatiquement {@code path} et {@code locations}, et on donne un type d'erreur précis.
 */
@Component
public class GraphQLExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
        ErrorType errorType;
        if (ex instanceof CompteNotFoundException) {
            errorType = ErrorType.NOT_FOUND;
        } else if (ex instanceof IllegalArgumentException) {
            errorType = ErrorType.BAD_REQUEST;
        } else {
            errorType = ErrorType.INTERNAL_ERROR;
        }
        return GraphqlErrorBuilder.newError(env)
                .message(ex.getMessage())
                .errorType(errorType)
                .build();
    }
}
