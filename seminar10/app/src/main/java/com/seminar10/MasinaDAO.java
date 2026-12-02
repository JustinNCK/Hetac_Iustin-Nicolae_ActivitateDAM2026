package com.seminar10;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MasinaDAO {
    @Insert
    void insertMasina(Masina masina);

    @Query("SELECT * FROM Masina")
    List<Masina> getAllMasina();

    @Query("SELECT * FROM Masina WHERE culoare = :culoare")
    List<Masina> getMasiniByCuloare(String culoare);

    @Update
    void update(Masina masina);

    @Delete
    void delete(Masina masina);

}
