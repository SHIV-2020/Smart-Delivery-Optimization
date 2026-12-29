# Dataset calculation reference

| KPI | Baseline | Prototype estimate | Change |
|---|---:|---:|---:|
| Total distance (km) | 77,598.98 | 51,835.23 | 33.20% reduction |
| Estimated transport cost (INR) | 789,636.39 | 527,223.59 | 33.23% reduction |
| Order allocation | — | 1,800 / 1,800 | 100% |

Historical service indicators: average delay 8.76 minutes; on-time rate 67.89% (1,222 / 1,800). These are not optimized predictions.

Method definitions:
- Baseline distance = sum of `Existing_Planned_Distance_Km`.
- Optimized distance = sum of the supplied matrix distance from each order's origin hub to its destination zone.
- Estimated cost = distance × vehicle type cost/km (same type/rate for both scenarios).
- Reduction = (baseline − prototype estimate) / baseline × 100.
