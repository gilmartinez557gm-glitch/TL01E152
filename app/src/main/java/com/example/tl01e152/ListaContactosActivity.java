package com.example.tl01e152;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ListaContactosActivity extends AppCompatActivity {

    ListView listView;
    ContactoDBHelper dbHelper;
    ArrayList<String> contactos;

    private static final int REQUEST_CALL = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_contactos);

        listView = findViewById(R.id.listViewContactos);
        dbHelper = new ContactoDBHelper(this);

        cargarLista();

        listView.setOnItemLongClickListener((parent, itemView, position, id) -> {

            String item = contactos.get(position);

            String[] datos = item.split(" - ");

            String pais = datos[0];
            String nombre = datos[1];
            String telefono = datos[2];
            String nota = datos[3];
            String imagen = datos.length > 4 ? datos[4] : "";

            String[] opciones = {"Editar", "Eliminar", "Compartir", "Llamar"};

            new AlertDialog.Builder(this)
                    .setTitle("Acción")
                    .setItems(opciones, (dialog, which) -> {

                        //  EDITAR
                        if (which == 0) {

                            AlertDialog.Builder builder = new AlertDialog.Builder(this);
                            builder.setTitle("Editar contacto");

                            android.view.View dialogView =
                                    getLayoutInflater().inflate(R.layout.dialog_editar, null);

                            EditText etPais = dialogView.findViewById(R.id.etPaisEdit);
                            EditText etNombre = dialogView.findViewById(R.id.etNombreEdit);
                            EditText etTelefono = dialogView.findViewById(R.id.etTelefonoEdit);
                            EditText etNota = dialogView.findViewById(R.id.etNotaEdit);
                            ImageView imgEdit = dialogView.findViewById(R.id.imgEdit);

                            etPais.setText(pais);
                            etNombre.setText(nombre);
                            etTelefono.setText(telefono);
                            etNota.setText(nota);

                            if (!imagen.isEmpty()) {
                                imgEdit.setImageURI(Uri.parse(imagen));
                            }

                            builder.setView(dialogView);

                            builder.setPositiveButton("Guardar", (d, w) -> {

                                boolean ok = dbHelper.actualizarContacto(
                                        nombre,
                                        etPais.getText().toString(),
                                        etNombre.getText().toString(),
                                        etTelefono.getText().toString(),
                                        etNota.getText().toString()
                                );

                                if (ok) {
                                    Toast.makeText(this, "Actualizado", Toast.LENGTH_SHORT).show();
                                    cargarLista();
                                } else {
                                    Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                                }
                            });

                            builder.setNegativeButton("Cancelar", (d, w) -> d.dismiss());
                            builder.show();
                        }

                        //  ELIMINAR
                        else if (which == 1) {

                            new AlertDialog.Builder(this)
                                    .setTitle("Confirmar eliminación")
                                    .setMessage("¿Seguro que deseas eliminar este contacto?")
                                    .setPositiveButton("Sí", (dialogInterface, i) -> {

                                        boolean eliminado = dbHelper.eliminarContactoPorNombre(nombre);

                                        if (eliminado) {
                                            Toast.makeText(this, "Eliminado", Toast.LENGTH_SHORT).show();
                                            cargarLista();
                                        } else {
                                            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .setNegativeButton("No", (d, i) -> d.dismiss())
                                    .show();
                        }

                        //  COMPARTIR
                        else if (which == 2) {

                            String mensaje =
                                    "Contacto:\n" +
                                            "País: " + pais + "\n" +
                                            "Nombre: " + nombre + "\n" +
                                            "Teléfono: " + telefono + "\n" +
                                            "Nota: " + nota;

                            Intent intent = new Intent(Intent.ACTION_SEND);
                            intent.setType("text/plain");
                            intent.putExtra(Intent.EXTRA_TEXT, mensaje);

                            startActivity(Intent.createChooser(intent, "Compartir contacto"));
                        }

                        //  LLAMAR
                        else if (which == 3) {

                            new AlertDialog.Builder(this)
                                    .setTitle("Llamar contacto")
                                    .setMessage("¿Deseas llamar a " + nombre + "?")
                                    .setPositiveButton("Llamar", (d, w) -> hacerLlamada(telefono))
                                    .setNegativeButton("Cancelar", (d, w) -> d.dismiss())
                                    .show();
                        }

                    })
                    .show();

            return true;
        });
    }

    //  LLAMADA SEGURA
    private void hacerLlamada(String telefono) {

        if (androidx.core.content.ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.CALL_PHONE)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {

            androidx.core.app.ActivityCompat.requestPermissions(
                    this,
                    new String[]{android.Manifest.permission.CALL_PHONE},
                    REQUEST_CALL);

            return;
        }

        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + telefono));
        startActivity(intent);
    }

    //   PERMISO DE LLAMADA
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CALL) {

            if (grantResults.length > 0 &&
                    grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this, "Permiso concedido, vuelve a llamar", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permiso denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    //  LISTA =
    private void cargarLista() {

        contactos = dbHelper.obtenerContactos();

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, contactos);

        listView.setAdapter(adapter);
    }
}