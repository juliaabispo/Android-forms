package com.example.forms;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class login extends AppCompatActivity {

    private static final String TAG = "LOGIN_DEBUG";

    private EditText inputEmail, inputSenha;
    private Button btnEntrar, btnIrCadastro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.login);
        inputEmail = findViewById(R.id.inputEmail);
        inputSenha = findViewById(R.id.inputSenha);
        btnEntrar = findViewById(R.id.btnEntrar);
        btnIrCadastro = findViewById(R.id.btnIrParaCadastro);
        SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);

        btnIrCadastro.setOnClickListener(v -> {
            Log.d(TAG, "Botão Ir para Cadastro clicado.");
            startActivity(new Intent(login.this, cadastro.class));
        });
        btnEntrar.setOnClickListener(v -> {
            Log.d(TAG, "Botão Entrar clicado.");
            String email = inputEmail.getText().toString().trim();
            String senha = inputSenha.getText().toString().trim();

            if (email.isEmpty() || senha.isEmpty()) {
                Log.w(TAG, "Campos vazios.");
                Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
                return;
            }

            String usuariosJson = prefs.getString("lista", "[]");
            Log.d(TAG, "JSON de usuários lido: " + usuariosJson);

            try {
                JSONArray lista = new JSONArray(usuariosJson);
                boolean encontrado = false;
                JSONObject usuarioLogado = null;
                Log.d(TAG, "Tentando login com Email: " + email);
                for (int i = 0; i < lista.length(); i++) {
                    JSONObject user = lista.getJSONObject(i);
                    Log.d(TAG, "Verificando usuário no índice " + i + ": " + user.toString());
                    String savedEmail = user.getString("email");
                    String savedSenha = user.getString("senha");

                    Log.d(TAG, "Comparando Email: '" + email + "' com '" + savedEmail + "'");
                    Log.d(TAG, "Comparando Senha: '" + senha + "' com '" + savedSenha + "'");

                    if (savedEmail.equals(email) && savedSenha.equals(senha)) {
                        Log.i(TAG, "Usuário ENCONTRADO!");
                        encontrado = true;
                        usuarioLogado = user;
                        break;
                    }
                }
                if (encontrado) {
                    Log.i(TAG, "Bloco IF ENCONTRADO foi executado. Navegando para tela.class...");

                    prefs.edit().putString("usuarioLogado", usuarioLogado.toString()).apply();
                    Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();


                    Intent intent = new Intent(login.this, tela.class);
                    startActivity(intent);

                } else {
                    Log.w(TAG, "Usuário NÃO encontrado com as credenciais fornecidas.");
                    Toast.makeText(this, "E-mail ou senha incorretos!", Toast.LENGTH_SHORT).show();
                }

            } catch (JSONException e) {
                Log.e(TAG, "Erro de JSON ao processar a lista de usuários.", e);
                Toast.makeText(this, "Erro ao ler dados de usuário.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}