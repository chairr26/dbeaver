/*
 * DBeaver - Universal Database Manager
 * Copyright (C) 2010-2026 DBeaver Corp and others
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jkiss.dbeaver.ui.editors.querybuilder.model;

/**
 * Operators available in the visual WHERE clause builder.
 */
public enum QBConditionOperator {
    EQUALS("=", true),
    NOT_EQUALS("<>", true),
    GREATER(">", true),
    GREATER_OR_EQUALS(">=", true),
    LESS("<", true),
    LESS_OR_EQUALS("<=", true),
    LIKE("LIKE", true),
    NOT_LIKE("NOT LIKE", true),
    IN("IN", true),
    NOT_IN("NOT IN", true),
    BETWEEN("BETWEEN", true),
    IS_NULL("IS NULL", false),
    IS_NOT_NULL("IS NOT NULL", false);

    private final String sql;
    private final boolean needsValue;

    QBConditionOperator(String sql, boolean needsValue) {
        this.sql = sql;
        this.needsValue = needsValue;
    }

    public String getSqlKeyword() {
        return sql;
    }

    /**
     * Whether this operator requires a value to be entered (IS [NOT] NULL do not).
     */
    public boolean needsValue() {
        return needsValue;
    }

    public boolean isSecondValueNeeded() {
        return this == BETWEEN;
    }
}
