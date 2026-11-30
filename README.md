# ⚡ ElectriSpark – Monthly Electricity Bill Estimator

An Android app (Java) that estimates a monthly electricity bill using block tariff rates, applies a rebate, and stores every estimate in a local SQLite database.

Developed by **Noor Fahtikah binti Mohammed Faisal** for **ICT602 – Mobile Technology and Development**, Faculty of Computer and Mathematical Sciences, UiTM.

## Features
- Choose the **month** (Jan – Dec) from a drop-down list
- Enter **electricity units used** (1 – 1000 kWh), with input validation and error messages
- Pick the **rebate** (0% – 5%) using a slider
- See **Total charges**, **Rebate amount**, **Final cost** and a block-by-block breakdown on the same page
- **Save** results to a local SQLite database
- **History** page: a ListView showing Month and Final cost, sorted by month
- **Detail** page: view month, units, total charges, rebate and final cost, then **edit** or **delete** the record
- **About** page: developer info, instructions, tariff rates, copyright and a link to this repository
- Custom theme colours, title bar and launcher icon

## Tariff rates
| Block | Rate (sen/kWh) |
|---|---|
| First 200 kWh (1 – 200) | 21.8 |
| Next 100 kWh (201 – 300) | 33.4 |
| Next 300 kWh (301 – 600) | 51.6 |
| Next 300 kWh (601 – 1000) | 54.6 |

**Final cost = Total charges − (Total charges × Rebate %)**

Example: 467 kWh → 200 × 0.218 + 100 × 0.334 + 167 × 0.516 = **RM 163.17**; with a 5% rebate the final cost is **RM 155.01**.

## How to use
1. Select the month.
2. Enter the units used (1 – 1000 kWh).
3. Slide to set the rebate (0% – 5%).
4. Tap **CALCULATE** to see the result.
5. Tap **SAVE TO HISTORY** to store it.
6. Tap **VIEW HISTORY** (or the list icon in the title bar) to see saved bills.
7. Tap a record to view its details, edit it (**UPDATE**) or remove it (**DELETE**).

## Download
The signed APK is available under **Releases** on this page.

## Demo video
YouTube: https://youtu.be/-Sy6Qb965LY?si=-9yl7NosAO1kDFpv

## Tech
- Android Studio, Java, min SDK 24
- SQLite (`SQLiteOpenHelper`) for offline storage
- Material Components (Slider, TextInputLayout, MaterialCardView)

© 2026 Noor Fahtikah binti Mohammed Faisal. All rights reserved.