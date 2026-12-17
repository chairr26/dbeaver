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
 * Optional aggregate function applied to a selected column.
 * When set to anything other than NONE, the generated query will also need
 * a GROUP BY clause for every other, non-aggregated, selected column - the
 * SQL generator takes care of that automatically (see QBSQLGenerator).
 */
public enum QBAggregateFunction {
    NONE(null),
    COUNT("COUNT"),
    COUNT_DISTINCT("COUNT(DISTINCT"),
    SUM("SUM"),
    AVG("AVG"),
    MIN("MIN"),
    MAX("MAX");

    private final String sql;

    QBAggregateFunction(String sql) {
        this.sql = sql;
    }

    public String getSqlKeyword() {
        return sql;
    }
}
