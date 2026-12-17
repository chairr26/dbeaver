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

import org.jkiss.code.NotNull;
import org.jkiss.code.Nullable;

/**
 * One row of the visual WHERE clause builder: {@code <column> <operator> <value>},
 * chained to the previous row with AND/OR.
 */
public class QBCondition extends QBModelObject {

    public enum Conjunction {
        AND, OR
    }

    private QBColumn column;
    private QBConditionOperator operator = QBConditionOperator.EQUALS;
    private String value = "";
    private String value2 = ""; // second operand, only used by BETWEEN
    private Conjunction conjunction = Conjunction.AND;
    /** when true, value/value2 are emitted verbatim (e.g. a sub-select or CURRENT_DATE) instead of being quoted as a literal */
    private boolean valueIsExpression;

    public QBCondition(@NotNull QBColumn column) {
        this.column = column;
    }

    @NotNull
    public QBColumn getColumn() {
        return column;
    }

    public void setColumn(@NotNull QBColumn column) {
        this.column = column;
    }

    @NotNull
    public QBConditionOperator getOperator() {
        return operator;
    }

    public void setOperator(@NotNull QBConditionOperator operator) {
        this.operator = operator;
    }

    @Nullable
    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Nullable
    public String getValue2() {
        return value2;
    }

    public void setValue2(String value2) {
        this.value2 = value2;
    }

    @NotNull
    public Conjunction getConjunction() {
        return conjunction;
    }

    public void setConjunction(@NotNull Conjunction conjunction) {
        this.conjunction = conjunction;
    }

    public boolean isValueIsExpression() {
        return valueIsExpression;
    }

    public void setValueIsExpression(boolean valueIsExpression) {
        this.valueIsExpression = valueIsExpression;
    }
}
