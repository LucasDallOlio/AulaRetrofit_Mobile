package com.senai.aularetrofit;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.senai.aularetrofit.adapter.UsuarioAdapter;
import com.senai.aularetrofit.database.AppDatabase;
import com.senai.aularetrofit.model.Usuario;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recycler;
    private UsuarioAdapter adapter;
    private List<Usuario> lista = new ArrayList<>();
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        Button btnCarregar = findViewById(R.id.btnCarregar);
        recycler = findViewById(R.id.recyclerUsuarios);
        
        adapter = new UsuarioAdapter(lista);
        
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        db = AppDatabase.getDatabase(this);

        carregarDoBanco(); // 1 - Carrega do Banco primeiro

        btnCarregar.setOnClickListener(view -> buscarDaApi()); // 2 - Busca da API

    }

    private void carregarDoBanco(){

        List<Usuario> usuarios = db.usuarioDAO().listarTodos();

        lista.clear();
        lista.addAll(usuarios);
        adapter.notifyDataSetChanged();

    }

    private void buscarDaApi() {

        ApiService api = RetrofitClient.getInstance().create(ApiService.class);

        Call<List<Usuario>> call = api.listarUsuario();

        call.enqueue(new Callback<List<Usuario>>() {
            @Override
            public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {
                if (response.isSuccessful()){

                    List<Usuario> usuarios = response.body();

                    // 3 - salva no banco

                    db.usuarioDAO().limparTabela();
                    db.usuarioDAO().inserirTodos(usuarios);

                    // 4 - atualiza a tela com os dados do banco
                    carregarDoBanco();


                }
            }

            @Override
            public void onFailure(Call<List<Usuario>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Erro ao carregar",
                        Toast.LENGTH_LONG ).show();

            }
        });


    }
}