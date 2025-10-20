package com.example.forms;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import org.json.JSONObject;
import java.util.ArrayList;

public class usuarioAdapter extends RecyclerView.Adapter<usuarioAdapter.ViewHolder> {

    private ArrayList<JSONObject> lista;
    private static final String TAG = "UsuarioAdapter";

    public usuarioAdapter(ArrayList<JSONObject> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (lista == null || position < 0 || position >= lista.size()) {
            Log.e(TAG, "Posição inválida ou lista nula. Posição: " + position);
            return;
        }
        JSONObject user = lista.get(position);
        if (user == null) {
            Log.e(TAG, "JSONObject nulo na posição: " + position);
            holder.txtNome.setText("Usuário inválido");

            holder.imgFoto.setImageResource(R.drawable.ic_launcher_background);
            return;
        }
        try {
            String nome = user.optString("nome", "Nome Indisponível");
            // Pega a URL, mas verifica se é realmente uma string válida
            String fotoUrl = null;
            if (user.has("fotoUrl") && !user.isNull("fotoUrl")) {
                fotoUrl = user.optString("fotoUrl", null);
            }

            holder.txtNome.setText(nome);
            Log.d(TAG, "Posição " + position + " - Nome: " + nome + " - Tentando carregar URL: '" + fotoUrl + "'");
            RequestOptions glideOptions = new RequestOptions()
                    .circleCrop()
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_background)
                    .diskCacheStrategy(DiskCacheStrategy.ALL);


            if (fotoUrl != null && !fotoUrl.trim().isEmpty() && !fotoUrl.equalsIgnoreCase("null")) {
                Glide.with(holder.itemView.getContext())
                        .load(fotoUrl.trim())
                        .apply(glideOptions)
                        .into(holder.imgFoto);
            } else {
                Log.w(TAG, "URL inválida ou ausente para: " + nome + ". Carregando imagem de erro.");
                Glide.with(holder.itemView.getContext())
                        .load(R.drawable.ic_launcher_background)
                        .apply(glideOptions)
                        .into(holder.imgFoto);
            }
        } catch (Exception e) {
            Log.e(TAG, "Erro EXCEÇÃO no onBindViewHolder na posição " + position, e);
            holder.txtNome.setText("Erro");
            holder.imgFoto.setImageResource(R.drawable.ic_launcher_background);
        }
    }

    @Override
    public int getItemCount() {
        return (lista != null) ? lista.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgFoto;
        TextView txtNome;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgFoto = itemView.findViewById(R.id.imgFoto);
            txtNome = itemView.findViewById(R.id.txtNome);
            if (imgFoto == null) Log.e(TAG, "ViewHolder: ImageView imgItemFoto não encontrada!");
            if (txtNome == null) Log.e(TAG, "ViewHolder: TextView txtItemNome não encontrada!");
        }
    }
}