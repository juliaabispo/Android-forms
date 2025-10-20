package com.example.forms;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

public class cadastro extends AppCompatActivity {

    private EditText inputNome, inputEmail, inputSenha;
    private Button btnCadastrar, btnVoltar;
    private ImageView imgFoto;
    private String savedImagePath = null;

    private ActivityResultLauncher<String> seletorDeImagem;
    private static final String TAG = "CadastroActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cadastro);

        inputNome = findViewById(R.id.inputNome);
        inputEmail = findViewById(R.id.inputEmail);
        inputSenha = findViewById(R.id.inputSenha);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        btnVoltar = findViewById(R.id.btnVoltar);
        imgFoto = findViewById(R.id.imgFoto);

        SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);
        btnVoltar.setOnClickListener(v -> {
            startActivity(new Intent(cadastro.this, login.class));
            finish();
        });
        seletorDeImagem = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        Log.d(TAG, "Imagem selecionada URI: " + uri.toString());
                        imgFoto.setImageURI(uri);
                        savedImagePath = saveImageToInternalStorage(uri);
                        if (savedImagePath != null) {
                            Log.d(TAG, "Imagem salva com sucesso em: " + savedImagePath);
                        } else {
                            Log.e(TAG, "Falha ao salvar a imagem selecionada.");
                            Toast.makeText(this, "Erro ao processar imagem", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.d(TAG, "Nenhuma imagem selecionada.");
                        savedImagePath = null;
                    }
                });
        imgFoto.setOnClickListener(v -> {
            Log.d(TAG, "ImageView clicada, abrindo seletor...");
            seletorDeImagem.launch("image/*");
        });
        btnCadastrar.setOnClickListener(v -> {
            String nome = inputNome.getText().toString().trim();
            String email = inputEmail.getText().toString().trim();
            String senha = inputSenha.getText().toString().trim();

            if (nome.isEmpty() || email.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
                return;
            }
            String usuariosJson = prefs.getString("lista", "[]");

            try {
                JSONArray lista = new JSONArray(usuariosJson);
                for (int i = 0; i < lista.length(); i++) {
                    JSONObject user = lista.getJSONObject(i);
                    if (user.optString("email").equalsIgnoreCase(email)) { // Use optString and ignoreCase
                        Toast.makeText(this, "E-mail já cadastrado!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
                JSONObject novo = new JSONObject();
                novo.put("nome", nome);
                novo.put("email", email);
                novo.put("senha", senha);
                if (savedImagePath != null) {
                    novo.put("fotoUrl", savedImagePath);
                    Log.d(TAG, "Salvando caminho da imagem: " + savedImagePath);
                } else {
                    String urlPadrao = "https://placekitten.com/200/200";
                    novo.put("fotoUrl", urlPadrao);
                    Log.w(TAG, "Nenhuma imagem selecionada/salva, usando URL padrão: " + urlPadrao);
                }
                lista.put(novo);
                prefs.edit().putString("lista", lista.toString()).apply();
                Log.d(TAG, "Lista de usuários salva: " + lista.toString());
                Toast.makeText(this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(cadastro.this, login.class));
                finish();
            } catch (JSONException e) {
                Log.e(TAG, "Erro de JSON ao cadastrar usuário.", e);
                Toast.makeText(this, "Erro ao salvar usuário", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private String saveImageToInternalStorage(Uri uri) {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        String uniqueFileName = "profile_" + UUID.randomUUID().toString() + ".jpg"; // Nome único para evitar conflitos
        File directory = getDir("profile_images", Context.MODE_PRIVATE); // Pasta privada do app
        File imageFile = new File(directory, uniqueFileName);

        try {
            inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                Log.e(TAG, "Não foi possível abrir InputStream para o URI: " + uri);
                return null;
            }
            outputStream = new FileOutputStream(imageFile);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            Log.d(TAG, "Imagem copiada para: " + imageFile.getAbsolutePath());
            return imageFile.getAbsolutePath();

        } catch (IOException e) {
            Log.e(TAG, "Erro ao copiar imagem para armazenamento interno", e);
            if (imageFile.exists()) {
                imageFile.delete();
            }
            return null;
        } finally {
            try {
                if (inputStream != null) inputStream.close();
                if (outputStream != null) outputStream.close();
            } catch (IOException e) {
                Log.e(TAG, "Erro ao fechar streams", e);
            }
        }
    }
}