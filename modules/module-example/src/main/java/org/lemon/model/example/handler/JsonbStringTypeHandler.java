package org.lemon.model.example.handler;

import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.StringTypeHandler;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

/**
 * 将原始 JSON 字符串作为 PostgreSQL jsonb 参数写入，读取沿用字符串处理。
 * <p>仅通过字段注解使用，避免影响其他 String 字段。JSON 格式由数据库校验。</p>
 */
public class JsonbStringTypeHandler extends StringTypeHandler {

    @Override
    public void setNonNullParameter(PreparedStatement statement, int index, String parameter, JdbcType jdbcType)
        throws SQLException {
        statement.setObject(index, parameter, Types.OTHER);
    }
}
