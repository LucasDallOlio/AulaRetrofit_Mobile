package com.senai.aularetrofit.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.senai.aularetrofit.R;
import com.senai.aularetrofit.model.Usuario;

import java.util.List;

public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.ViewHolder>{

    public interface OnItemLongClick {

        void onLongClick(Usuario usuario);


    }

    private List<Usuario> lista;
    private OnItemLongClick listener;

    public UsuarioAdapter(List<Usuario> lista, OnItemLongClick listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UsuarioAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout
                .simple_list_item_2, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UsuarioAdapter.ViewHolder holder, int position) {

        Usuario usuario = lista.get(position);

        holder.txt1.setText(usuario.getName());
        holder.txt2.setText(usuario.getEmail());
        holder.itemView.setOnClickListener( view -> {
            listener.onLongClick(usuario);
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{

        TextView txt1, txt2;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            txt1 = itemView.findViewById(android.R.id.text1);
            txt2 = itemView.findViewById(android.R.id.text2);
        }
    }
}
