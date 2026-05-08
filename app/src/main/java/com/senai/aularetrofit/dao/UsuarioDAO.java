package com.senai.aularetrofit.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.senai.aularetrofit.model.Usuario;

import java.util.List;

@Dao
public interface UsuarioDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void inserirTodos(List<Usuario> usuarios);

    @Query("SELECT * FROM usuarios ORDER BY name asc")
    List<Usuario> listarTodos();

    @Query("DELETE FROM usuarios")
    void limparTabela();
    @Query("DELETE FROM usuarios WHERE id = :id")
    void deletarPorId(int id);

}
