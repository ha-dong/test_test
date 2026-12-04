package com.app.yeoback_backend.mybatis.handler;

import com.app.yeoback_backend.common.enumeration.DestinationType;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.*;

/** 여행지 타입 (DB: destination_type, 소문자 enum) */
@MappedTypes(DestinationType.class)
public class DestinationTypeHandler extends BaseTypeHandler<DestinationType> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, DestinationType parameter, JdbcType jdbcType) throws SQLException {
        ps.setObject(i, parameter.getValue(), Types.OTHER);
    }

    @Override
    public DestinationType getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return DestinationType.from(rs.getString(columnName));
    }

    @Override
    public DestinationType getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return DestinationType.from(rs.getString(columnIndex));
    }

    @Override
    public DestinationType getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return DestinationType.from(cs.getString(columnIndex));
    }
}
