# PoV classification counts by package manager

| package manager | out-of-memory | time-blowout | stackoverflow/shallow | stackoverflow/medium | stackoverflow/deep | timeout | domain-error/bound | domain-error/cycle | domain-error/invalid | domain-error/unknown | domain-error/verdict | stackoverflow | time-blowout/domain-error | total |
|:--|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|--:|
| mvn | 3 | 3 | 3 | 2 | 23 | 54 | 22 | 2 | 1 | 0 | 1 | 2 | 1 | 117 |
| npm | 0 | 1 | 1 | 6 | 4 | 28 | 9 | 0 | 0 | 1 | 0 | 0 | 0 | 50 |
| pypi | 0 | 2 | 1 | 23 | 2 | 21 | 5 | 1 | 1 | 3 | 2 | 0 | 4 | 65 |
| go | 4 | 4 | 0 | 0 | 0 | 51 | 17 | 0 | 1 | 0 | 0 | 0 | 0 | 77 |
| all | 7 | 10 | 5 | 31 | 29 | 154 | 53 | 3 | 3 | 4 | 3 | 2 | 5 | 309 |

_Counts of rows in `reviewed.csv` by `package_manager` (rows) and `reviewed_category` (columns). The `all` row and `total` column are aggregates._
