package com.seminar10;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName = "Masina")
public class Masina {
    @PrimaryKey(autoGenerate = true)
    private int id;
    @ColumnInfo(name = "culoare")
    private String culoare;
    private double capacitateRezervor;
    public Masina(String culoare, double capacitateRezervor) {
        this.culoare = culoare;
        this.capacitateRezervor = capacitateRezervor;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCuloare() {
        return culoare;
    }

    public void setCuloare(String culoare) {
        this.culoare = culoare;
    }

    public double getCapacitateRezervor() {
        return capacitateRezervor;
    }

    public void setCapacitateRezervor(double capacitateRezervor) {
        this.capacitateRezervor = capacitateRezervor;
    }

    @Override
    public String toString() {
        return "Masina{" +
                "id=" + id +
                ", culoare='" + culoare + '\'' +
                ", capacitateRezervor=" + capacitateRezervor +
                '}';
    }
}
