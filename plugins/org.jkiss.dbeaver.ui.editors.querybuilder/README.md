# Visual Query Builder (Community Edition)

A drag-and-drop SQL query builder for DBeaver Community Edition: drag tables
onto a canvas, tick the columns you want, drag a line between two columns to
create a JOIN, and watch the SQL get generated live - the same idea as
DBeaver's own **Visual Query Builder**, which today is only available in the
Lite/Enterprise/Ultimate/Team editions (see the "Prior art" section below).

## What's included

- **Canvas** (`part`, `policy`, `figures` packages): tables as draggable
  boxes, one row per column with a checkbox (checked = included in `SELECT`),
  drag-and-drop from the Database Navigator to add tables, drag a connection
  between two columns to create a JOIN.
- **JOIN editing**: INNER / LEFT / LEFT OUTER / RIGHT / RIGHT OUTER / FULL /
  FULL OUTER / CROSS, changeable from a small menu on the join's badge; a red
  "x" on the badge deletes the join (also available via Delete key).
- **"No key found" warning** (`QBKeyUtils`, `QBColumnConnectionEditPolicy`):
  when you connect two columns that aren't linked by a declared (or virtual)
  foreign key, a confirmation dialog asks you to double check before the join
  is created - it never blocks you, it just makes sure the join was
  intentional.
- **WHERE tab** (`QBWherePanel`): add/remove conditions, pick the operator
  (`=`, `<>`, `>`, `>=`, `<`, `<=`, `LIKE`, `NOT LIKE`, `IN`, `NOT IN`,
  `BETWEEN`, `IS [NOT] NULL`), chain them with AND/OR.
- **ORDER BY tab** (`QBOrderByPanel`): add/remove sort columns, ASC/DESC.
- **DISTINCT** checkbox and a row **LIMIT** spinner (dialect-aware, via
  `SQLDialect#getOffsetLimitQueryPart`).
- **Aggregates**: COUNT / COUNT DISTINCT / SUM / AVG / MIN / MAX per column,
  with GROUP BY generated automatically for the non-aggregated columns.
- **Cartesian product warning**: if two or more tables end up on the canvas
  without any join connecting them, the editor warns once that the query will
  combine every row of one with every row of the other.
- Entry point: right-click any node of a connection in the Database
  Navigator -> **Open Query Builder**. The canvas opens empty; drag in the
  tables you need. Joins backed by a declared foreign key are created
  automatically when a table is dropped, everything else is joined by hand.
- "Copy" and "Open in SQL Editor" buttons on the SQL preview tab, the latter
  via `UIServiceSQL#openSQLConsole` so the generated query becomes a normal,
  saveable `.sql` script.

## Prior art / why this doesn't duplicate anything

DBeaver's existing "Visual Query Builder" is gated to the Lite, Enterprise,
Ultimate and Team editions - it does not exist in the open-source Community
Edition. This plugin is a from-scratch, independent implementation for CE; it
shares no code with the proprietary feature (which isn't part of this
repository anyway).

It *does* reuse a few small, already-public pieces of the **ER Diagram**
plugin (`org.jkiss.dbeaver.ui.editors.erd`), since that editor already solved
some of the same UI problems:

- `org.jkiss.dbeaver.ui.editors.erd.figures.CustomCheckBoxFigure` - the exact
  per-row checkbox widget, reused as-is for the column SELECT checkboxes.
- The general GEF (draw2d/Zest) approach to a free-form table canvas with
  drag-to-connect columns, which this plugin's `part`/`policy` packages follow
  closely but implement independently against a purpose-built model
  (`model` package) instead of ERD's `ERDEntity`/`ERDAssociation`, because a
  JOIN condition is a different concept from a virtual foreign key and
  shouldn't touch the data source's virtual-model persistence.

## Known limitations / good follow-up tasks

- One join per pair of tables, on a single column pair (no composite-key
  joins yet - `QBQueryModel#findJoinBetween` would need to become
  multi-valued).
- `QBSQLGenerator`'s WHERE-value literal quoting is a naive numeric-vs-string
  guess (see `renderValue`); a follow-up should consult the column's
  `DBSTypedObject#getDataKind()` instead.
- Undoing a table removal restores its joins but not WHERE/ORDER BY entries
  that referenced its columns (see the NOTE in `QBTableRemoveCommand`).
- No persistence yet - a query builder document is a fresh, in-memory session
  every time ("Open in SQL Editor" is the supported way to keep the result).
- No GROUP BY editor beyond the automatic one aggregates trigger, and no
  sub-selects/UNIONs - out of scope for a v1.
- Not yet covered by automated tests; `QBSQLGenerator` and `QBQueryModel` were
  written to be plain, side-effect-free model code specifically so unit tests
  are easy to add.

## Building and trying it out

This plugin was written directly against the real DBeaver CE source tree and
follows the exact structure of `org.jkiss.dbeaver.ui.editors.erd` (manifest,
`plugin.xml`, `build.properties`, `pom.xml`), and has been registered in:

- `plugins/pom.xml` (Maven/Tycho reactor module list)
- `features/org.jkiss.dbeaver.ui.feature/feature.xml` (product feature)

To try it:

1. Import the DBeaver workspace into Eclipse PDE (or open it in IntelliJ with
   the Eclipse plugin, per `https://github.com/dbeaver/dbeaver/wiki/Develop-in-IDEA`),
   making sure this new `org.jkiss.dbeaver.ui.editors.querybuilder` plugin is
   included as a project.
2. Launch the DBeaver runtime configuration as usual.
3. In the Database Navigator, right-click a table (or several, or a whole
   schema) on a connected data source -> **Open Query Builder**.

This was written in a sandbox without an Eclipse/SWT/GEF runtime available,
so it has **not** been compiled or run yet - it was written by closely
mirroring the ERD plugin's exact class structure and by cross-checking every
non-obvious API call (e.g. `DBSEntity#getAssociations`, `SQLDialect#getOffsetLimitQueryPart`,
`UIServiceSQL#openSQLConsole`) against the real interfaces in this source
tree. The most likely spots to need a small compiler-guided fix on first
build are the exact GEF/draw2d API surface in the `part`/`policy` packages
(`GraphicalNodeEditPolicy`, `XYLayoutEditPolicy`, `ConnectionLocator`), since
those come from the Eclipse GEF target-platform jars rather than from this
source tree, so they couldn't be grepped and confirmed the way the DBeaver
model APIs could.
