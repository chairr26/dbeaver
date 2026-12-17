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
 * Supported JOIN types for the visual query builder.
 */
public enum QBJoinType {
    INNER("INNER JOIN"),
    LEFT("LEFT JOIN"),
    LEFT_OUTER("LEFT OUTER JOIN"),
    RIGHT("RIGHT JOIN"),
    RIGHT_OUTER("RIGHT OUTER JOIN"),
    FULL("FULL JOIN"),
    FULL_OUTER("FULL OUTER JOIN"),
    CROSS("CROSS JOIN");

    private final String sql;

    QBJoinType(String sql) {
        this.sql = sql;
    }

    /**
     * SQL keyword sequence to emit for this join type (e.g. "LEFT OUTER JOIN").
     * CROSS joins never carry an ON clause.
     */
    public String getSqlKeyword() {
        return sql;
    }

    public boolean supportsCondition() {
        return this != CROSS;
    }

    /**
     * Short label used on the connection badge drawn on the canvas (e.g. "INNER").
     */
    public String getShortLabel() {
        return name().replace('_', ' ');
    }
}
