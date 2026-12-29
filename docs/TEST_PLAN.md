# Functional test plan

| ID | Scenario | Expected result |
|---|---|---|
| T01 | Valid order, available same-hub/type vehicle and sufficient capacity | Order assigned to an eligible vehicle |
| T02 | Matching vehicle is Maintenance | Maintenance vehicle excluded |
| T03 | Package exceeds all matching vehicle capacities | Order unallocated with explicit reason |
| T04 | Missing hub-zone matrix entry | Validation failure / no silent distance |
| T05 | Duplicate or null order ID during import | Import rejected or duplicate flagged |
| T06 | No available compatible vehicle | Order unallocated |
| T07 | Full supplied dataset | 1,800 orders, 100% allocation; KPIs match the reference calculations |

## Reference dataset checks
- Delivery orders: 1,800 rows.
- Vehicles: 52 rows, 46 marked Available.
- Distance matrix: 144 directed entries.
- Baseline distance: 77,598.98 km.
- Matrix-based optimized distance: 51,835.23 km.
- Distance reduction: 33.20%.
- Historical average delay: 8.76 minutes; historical on-time rate: 67.89%.

Run each test after importing the data and record actual output, pass/fail and screenshot evidence. The full dataset result is a data-backed reference calculation; capture the actual UI/API response from your own run before submission.
