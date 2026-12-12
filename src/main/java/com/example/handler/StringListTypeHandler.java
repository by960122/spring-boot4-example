package com.example.handler;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.springframework.util.StringUtils;

/**
 * @author: BYDylan
 * @date: 2026-12-12 21:48:23
 * @description: mybaits 字段转换 将数据库中1,2,3 转为 java List 接收.用法,在 @Select 下使用 Results(@Result(property = "deptName",
 *     column = "dept_name",typeHandler = ListTypeHandler.class)}) 如需使用xml形式. <result column="dept_name"
 *     property="deptName" typeHandler="com.example.handler.type.ListTypeHandler" />
 */
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {

    private static final String DELIM = ",";

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType)
        throws SQLException {
        String value = StringUtils.collectionToDelimitedString(parameter, DELIM);
        ps.setString(i, value);
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parse(rs.getString(columnName));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parse(rs.getString(columnIndex));
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parse(cs.getString(columnIndex));
    }

    private List<String> parse(String value) {
        // tokenizeToStringArray 对 null 安全返回空数组; List.of 返回不可变列表
        return List.of(StringUtils.tokenizeToStringArray(value, DELIM));
    }
}
