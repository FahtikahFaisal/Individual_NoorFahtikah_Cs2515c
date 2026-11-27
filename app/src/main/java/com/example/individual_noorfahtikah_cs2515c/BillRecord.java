package com.example.individual_noorfahtikah_cs2515c;

/** One saved bill estimate (one row in the "bill" table). */
public class BillRecord {

    private long id;
    private String month;
    private int monthIndex;      // 1 = January ... 12 = December
    private int units;           // kWh
    private int rebate;          // percent (0 - 5)
    private double totalCharges; // RM
    private double finalCost;    // RM

    public BillRecord(long id, String month, int monthIndex, int units, int rebate,
                      double totalCharges, double finalCost) {
        this.id = id;
        this.month = month;
        this.monthIndex = monthIndex;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    public long getId() { return id; }
    public String getMonth() { return month; }
    public int getMonthIndex() { return monthIndex; }
    public int getUnits() { return units; }
    public int getRebate() { return rebate; }
    public double getTotalCharges() { return totalCharges; }
    public double getFinalCost() { return finalCost; }

    public void setId(long id) { this.id = id; }
    public void setMonth(String month) { this.month = month; }
    public void setMonthIndex(int monthIndex) { this.monthIndex = monthIndex; }
    public void setUnits(int units) { this.units = units; }
    public void setRebate(int rebate) { this.rebate = rebate; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}
