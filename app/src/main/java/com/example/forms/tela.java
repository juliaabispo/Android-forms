package com.example.forms;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class tela extends AppCompatActivity {
    private RecyclerView recyclerUsuarios;
    private EditText edtPesquisa;
    private Button btnLogout;
    private ImageView imgUserHeader;
    private TextView txtNomeHeader;
    private ArrayList<JSONObject> listaUsuarios = new ArrayList<>();
    private ArrayList<JSONObject> listaFiltrada = new ArrayList<>();
    private usuarioAdapter adapter;
    private static final String TAG = "TelaActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela);

        recyclerUsuarios = findViewById(R.id.recyclerUsuarios);
        edtPesquisa = findViewById(R.id.edtPesquisa);
        btnLogout = findViewById(R.id.btnLogout);
        imgUserHeader = findViewById(R.id.imgUserHeader);
        txtNomeHeader = findViewById(R.id.txtNomeHeader);

        recyclerUsuarios.setLayoutManager(new LinearLayoutManager(this));
        SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);
        String usuariosJson = prefs.getString("lista", "[]");
        String usuarioLogadoJson = prefs.getString("usuarioLogado", null);
        Log.d(TAG, "JSON Usuário Logado lido: " + usuarioLogadoJson);

        try {

            listaUsuarios.clear();
            JSONArray listaJsonArray = new JSONArray(usuariosJson);
            for (int i = 0; i < listaJsonArray.length(); i++) {
                listaUsuarios.add(listaJsonArray.getJSONObject(i));
            }
            Log.d(TAG, "Carregados " + listaUsuarios.size() + " usuários.");


            listaFiltrada.clear();
            listaFiltrada.addAll(listaUsuarios);
            if (adapter == null) {
                adapter = new usuarioAdapter(listaFiltrada);
                recyclerUsuarios.setAdapter(adapter);
            } else {
                adapter.notifyDataSetChanged();
            }



            if (usuarioLogadoJson != null) {
                JSONObject userLogado = new JSONObject(usuarioLogadoJson);
                String nomeHeader = userLogado.optString("nome", "Usuário");
                String fotoUrlHeader = null;
                if (userLogado.has("fotoUrl") && !userLogado.isNull("fotoUrl")) {
                    fotoUrlHeader = userLogado.optString("fotoUrl", null);
                }

                txtNomeHeader.setText(nomeHeader);
                Log.d(TAG, "Header - Nome: " + nomeHeader + " - Tentando carregar URL: '" + fotoUrlHeader + "'");
                RequestOptions glideOptionsHeader = new RequestOptions()
                        .circleCrop()
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_background)
                        .diskCacheStrategy(DiskCacheStrategy.ALL);

                if (fotoUrlHeader != null && !fotoUrlHeader.trim().isEmpty() && !fotoUrlHeader.equalsIgnoreCase("null")) {
                    Glide.with(this)
                            .load(fotoUrlHeader.trim())
                            .apply(glideOptionsHeader)
                            .into(imgUserHeader);
                } else {
                    Log.w(TAG, "URL do header inválida ou ausente. Carregando imagem de erro.");
                    Glide.with(this)
                            .load(R.drawable.ic_launcher_background)
                            .apply(glideOptionsHeader)
                            .into(imgUserHeader);
                }
            } else {
                Log.w(TAG, "Nenhum usuário logado JSON encontrado.");
                txtNomeHeader.setText("Visitante");
                imgUserHeader.setImageResource(R.drawable.ic_launcher_foreground);
            }

        } catch (JSONException e) {
            Log.e(TAG, "Erro de JSON no onCreate", e);
            Toast.makeText(this, "Erro ao carregar dados.", Toast.LENGTH_SHORT).show();
        }

        edtPesquisa.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarUsuarios(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnLogout.setOnClickListener(v -> {
            Log.d(TAG, "Botão Logout clicado.");
            prefs.edit().remove("usuarioLogado").apply();
            Intent intent = new Intent(tela.this, login.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
    private void filtrarUsuarios(String texto) {
        Log.d(TAG, "Filtrando por: " + texto);
        listaFiltrada.clear();
        if (texto.isEmpty()) {
            listaFiltrada.addAll(listaUsuarios);
        } else {
            String textoBuscaLower = texto.toLowerCase().trim();
            for (JSONObject user : listaUsuarios) {
                try {
                    String nomeUser = user.optString("nome", "").toLowerCase();
                    if (nomeUser.contains(textoBuscaLower)) {
                        listaFiltrada.add(user);
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Erro ao filtrar usuário: " + (user != null ? user.toString() : "null"), e);
                }
            }
        }
        Log.d(TAG, "Itens filtrados: " + listaFiltrada.size());
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        } else {
            Log.e(TAG, "Adapter NULO ao tentar notificar filtro!");
        }
    }
}