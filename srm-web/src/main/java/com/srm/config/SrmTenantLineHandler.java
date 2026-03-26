package com.srm.config;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;

import java.util.List;

/**
 * MyBatis-Plus tenant handler — auto-appends tenant_id condition to all queries.
 */
public class SrmTenantLineHandler implements TenantLineHandler {

    /** Tables that should NOT be tenant-filtered (join tables, etc.) */
    private static final List<String> IGNORE_TABLES = List.of(
            "sys_user_role", "sys_role_menu"
    );

    @Override
    public Expression getTenantId() {
        Long tenantId = TenantContextHolder.get();
        return new LongValue(tenantId != null ? tenantId : 0L);
    }

    @Override
    public String getTenantIdColumn() {
        return "tenant_id";
    }

    @Override
    public boolean ignoreTable(String tableName) {
        return IGNORE_TABLES.contains(tableName);
    }
}
