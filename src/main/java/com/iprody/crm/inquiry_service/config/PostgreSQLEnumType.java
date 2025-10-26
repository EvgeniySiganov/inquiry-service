package com.iprody.crm.inquiry_service.config;

import org.hibernate.type.AbstractSingleColumnStandardBasicType;
import org.hibernate.type.descriptor.jdbc.VarcharJdbcType;
import org.hibernate.type.descriptor.java.EnumJavaType;

public class PostgreSQLEnumType<E extends Enum<E>> extends AbstractSingleColumnStandardBasicType<E> {

    public PostgreSQLEnumType(final Class<E> type) {
        super(VarcharJdbcType.INSTANCE, new EnumJavaType<>(type));
    }

    @Override
    public String getName() {
        return "pg_enum";
    }
}
