package com.senai.aularetrofit;

import android.content.SharedPreferences;
import android.net.Network;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.senai.aularetrofit.adapter.UsuarioAdapter;
import com.senai.aularetrofit.database.AppDatabase;
import com.senai.aularetrofit.model.Usuario;
import com.senai.aularetrofit.util.NetworkUtil;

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
    private SharedPreferences prefs;
    private ProgressBar progress;
    private int pagina = 1;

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

        recycler = findViewById(R.id.recyclerUsuarios);
        progress = findViewById(R.id.progress);

        adapter = new UsuarioAdapter(lista, usuario -> {

            new AlertDialog.Builder(this)
                    .setTitle("Excluir")
                    .setMessage("Deseja excluir " + usuario.getName() + "?")
                    .setPositiveButton("Sim", (dialog, which) -> {
                        db.usuarioDAO().deletarPorId(usuario.getId());
                        carregarDoBanco();
                        Toast.makeText(this, "Excluido com sucesso!",
                                Toast.LENGTH_LONG).show();
                    })
                    .setNegativeButton("Não", null).show();

        });
        
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        db = AppDatabase.getDatabase(this);

        prefs = getSharedPreferences("config", MODE_PRIVATE);

        carregarDoBanco(); // 1 - Carrega do Banco primeiro
        if (NetworkUtil.temInternet(this)){
            if (deveAtualizar()){
                buscarDaApi();
            } else {
                Toast.makeText(this, "Dados recentes (cache", Toast.LENGTH_LONG).show();
            }} else {
                Toast.makeText(this, "Sem internet - usnado dados locais",
                    Toast.LENGTH_SHORT).show();
        }

        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);

                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        recyclerView.getLayoutManager();

                int total = layoutManager.getItemCount();
                int ultimo = layoutManager.findLastVisibleItemPosition();

                if (ultimo == total - 1){
                    carregarMais();
                }

            }
        });

    }

    private void carregarDoBanco(){

        List<Usuario> usuarios = db.usuarioDAO().listarTodos();

        lista.clear();
        lista.addAll(usuarios);
        adapter.notifyDataSetChanged();

    }

    private void buscarDaApi() {

        progress.setVisibility(View.VISIBLE);

        ApiService api = RetrofitClient.getInstance().create(ApiService.class);

        Call<List<Usuario>> call = api.listarUsuario();

        call.enqueue(new Callback<List<Usuario>>() {
            @Override
            public void onResponse(Call<List<Usuario>> call, Response<List<Usuario>> response) {

                progress.setVisibility(View.GONE);
                if (response.isSuccessful()){

                    List<Usuario> usuarios = response.body();

                    // 3 - salva no banco

                    db.usuarioDAO().limparTabela();
                    db.usuarioDAO().inserirTodos(usuarios);

                    salvarMomentoAtualizacao();

                    // 4 - atualiza a tela com os dados do banco
                    carregarDoBanco();

                }
            }

            @Override
            public void onFailure(Call<List<Usuario>> call, Throwable t) {
                progress.setVisibility(View.GONE);

                Toast.makeText(MainActivity.this, "Erro ao carregar",
                        Toast.LENGTH_LONG ).show();

            }
        });
    }

    private boolean deveAtualizar(){
        long ultimoUpdate = prefs.getLong("ultimo_update", 0);

        long agora = System.currentTimeMillis();

        long intervalo = 60000;

        return (agora - ultimoUpdate) > intervalo;
    }

    private void salvarMomentoAtualizacao(){
        prefs.edit().putLong("ultimo_update", System.currentTimeMillis()).apply();
    }

    private void carregarMais(){
        pagina++;

        Toast.makeText(this, "Carregando página" + pagina, Toast.LENGTH_LONG).show();

        buscarDaApi();

    }
}