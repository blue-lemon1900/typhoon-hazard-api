package org.lemon.model.example.handler;

import org.apache.ibatis.type.JdbcType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonbStringTypeHandlerTest {

    private final JsonbStringTypeHandler handler = new JsonbStringTypeHandler();

    @Test
    void bindsJsonUsingPostgresOtherType() throws SQLException {
        List<List<Object>> calls = new ArrayList<>();
        PreparedStatement statement = proxy(PreparedStatement.class, (target, method, arguments) -> {
            assertEquals("setObject", method.getName());
            calls.add(List.of(arguments));
            return null;
        });
        for (String json : List.of("{\"30KTS\":[100,90,80,70]}", "[]", "null")) {
            handler.setParameter(statement, 2, json, JdbcType.OTHER);
            assertEquals(List.of(2, json, Types.OTHER), calls.getLast());
        }
    }

    @Test
    void bindsSqlNullWithOtherType() throws SQLException {
        PreparedStatement statement = proxy(PreparedStatement.class, (target, method, arguments) -> {
            assertEquals("setNull", method.getName());
            assertArrayEquals(new Object[]{1, Types.OTHER}, arguments);
            return null;
        });
        handler.setParameter(statement, 1, null, JdbcType.OTHER);
    }

    @Test
    void readsJsonAndSqlNullAsStrings() throws SQLException {
        for (String json : new String[]{"{\"30KTS\":[100,90,80,70]}", "[]", "null", null}) {
            InvocationHandler reader = (target, method, arguments) -> {
                assertEquals("getString", method.getName());
                return json;
            };
            ResultSet resultSet = proxy(ResultSet.class, reader);
            assertEquals(json, handler.getResult(resultSet, "wind_radii"));
            assertEquals(json, handler.getResult(resultSet, 1));
            assertEquals(json, handler.getResult(proxy(CallableStatement.class, reader), 1));
        }
    }

    @Test
    void propagatesJdbcErrors() {
        SQLException error = new SQLException("Invalid jsonb");
        PreparedStatement statement = proxy(PreparedStatement.class, (target, method, arguments) -> {
            throw error;
        });
        assertSame(error, assertThrows(SQLException.class,
            () -> handler.setNonNullParameter(statement, 1, "invalid-json", JdbcType.OTHER)));
    }

    private static <T> T proxy(Class<T> type, InvocationHandler invocationHandler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, invocationHandler));
    }
}
