package com.example.tl01e152;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;
import android.widget.ArrayAdapter;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerPais;
    EditText etNombre, etTelefono, etNota;
    ImageButton imgContacto;
    Button btnGuardar, btnLista;

    ContactoDBHelper dbHelper;

    private static final int PICK_IMAGE = 1;
    String imagenUri = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // REFERENCIAS
        spinnerPais = findViewById(R.id.spinnerPais);
        etNombre = findViewById(R.id.etNombre);
        etTelefono = findViewById(R.id.etTelefono);
        etNota = findViewById(R.id.etNota);

        imgContacto = findViewById(R.id.imgContacto);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnLista = findViewById(R.id.btnLista);

        dbHelper = new ContactoDBHelper(this);

        //  SPINNER DE LOS PAISES
        ArrayList<String> paises = new ArrayList<>();
        paises.add("Honduras (+504)");
        paises.add("Guatemala (+502)");
        paises.add("Costa Rica (+506)");
        paises.add("El Salvador (+503)");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                paises
        );

        spinnerPais.setAdapter(adapter);

        // REGEX
        InputFilter soloLetras = (source, start, end, dest, dstart, dend) ->
                source.toString().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]*") ? null : "";

        InputFilter soloNumeros = (source, start, end, dest, dstart, dend) ->
                source.toString().matches("[0-9]*") ? null : "";

        etNombre.setFilters(new InputFilter[]{soloLetras});
        etTelefono.setFilters(new InputFilter[]{soloNumeros});

        // LA IMAGEN
        imgContacto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE);
        });

        //  GUARDAR
        btnGuardar.setOnClickListener(v -> {

            String pais = spinnerPais.getSelectedItem().toString();
            String nombre = etNombre.getText().toString().trim();
            String telefono = etTelefono.getText().toString().trim();
            String nota = etNota.getText().toString().trim();

            if (nombre.isEmpty() || telefono.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            if (telefono.length() != 8) {
                etTelefono.setError("Debe tener 8 dígitos");
                return;
            }

            if (!nota.matches("[a-zA-Z0-9áéíóúÁÉÍÓÚñÑ ,.]*")) {
                etNota.setError("Caracter inválido");
                return;
            }

            boolean insertado = dbHelper.insertarContacto(
                    pais,
                    nombre,
                    telefono,
                    nota,
                    imagenUri
            );

            if (insertado) {
                Toast.makeText(this, "Contacto guardado", Toast.LENGTH_SHORT).show();

                etNombre.setText("");
                etTelefono.setText("");
                etNota.setText("");
                imgContacto.setImageResource(android.R.drawable.ic_menu_camera);
                imagenUri = "";

            } else {
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            }
        });

        // LA LISTA
        btnLista.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListaContactosActivity.class);
            startActivity(intent);
        });
    }

    // RESULTADO DE LA IMAGEN
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {

            Uri uri = data.getData();
            imagenUri = uri.toString();

            imgContacto.setImageURI(uri);
        }
    }
}