package com.app.yeoback_backend.mybatis.handler;

import com.app.yeoback_backend.common.enumeration.CompanionStatus;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;
import org.apache.ibatis.type.TypeHandler;

import java.sql.*;

// 회원 동행 초대 상태 (DB: companion_status)
@MappedTypes(CompanionStatus.class)
public class CompanionStatusHandler implements TypeHandler<CompanionStatus> {
    @Override
    public void setParameter(PreparedStatement ps, int i, CompanionStatus parameter, JdbcType jdbcType) throws SQLException {
        if (parameter == null) {
            ps.setNull(i, Types.OTHER);
            return;
        }
        ps.setObject(i, parameter.getValue(), Types.OTHER);
    }

    @Override
    public CompanionStatus getResult(ResultSet rs, int columnIndex) throws SQLException {
        return CompanionStatus.getCompanionStatus(rs.getString(columnIndex));
    }

    @Override
    public CompanionStatus getResult(ResultSet rs, String columnName) throws SQLException {
        return CompanionStatus.getCompanionStatus(rs.getString(columnName));
    }

    @Override
    public CompanionStatus getResult(CallableStatement cs, int columnIndex) throws SQLException {
        return CompanionStatus.getCompanionStatus(cs.getString(columnIndex));
    }
}
