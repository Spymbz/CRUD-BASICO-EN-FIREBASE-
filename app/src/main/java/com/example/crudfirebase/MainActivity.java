package com.example.crudfirebase; // Asegúrate que coincida con tu paquete

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText etNotaId, etTitulo, etContenido;
    // Referencia a la base de datos de Firebase
    private DatabaseReference baseDatos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar la referencia de Firebase
        // Apuntamos al nodo "notas" (se creará si no existe)
        baseDatos = FirebaseDatabase.getInstance().getReference("notas");

        // Enlazar vistas
        etNotaId = findViewById(R.id.etNotaId);
        etTitulo = findViewById(R.id.etTitulo);
        etContenido = findViewById(R.id.etContenido);
    }

    // --- INSERT (Crear) ---
    public void crearNota(View view) {
        String id = etNotaId.getText().toString();
        String titulo = etTitulo.getText().toString();
        String contenido = etContenido.getText().toString();

        if (id.isEmpty()) {
            Toast.makeText(this, "Debe ingresar un ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Creamos un mapa (clave-valor) para guardar los datos
        Map<String, Object> nota = new HashMap<>();
        nota.put("titulo", titulo);
        nota.put("contenido", contenido);

        baseDatos.child(id).setValue(nota)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(MainActivity.this, "Nota Creada", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(MainActivity.this, "Error al crear", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // --- SELECT (Leer) ---
    public void leerNota(View view) {
        String id = etNotaId.getText().toString();

        if (id.isEmpty()) {
            Toast.makeText(this, "Debe ingresar un ID para buscar", Toast.LENGTH_SHORT).show();
            return;
        }

        baseDatos.child(id).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (task.isSuccessful() && task.getResult().exists()) {
                    DataSnapshot snapshot = task.getResult();
                    String titulo = snapshot.child("titulo").getValue(String.class);
                    String contenido = snapshot.child("contenido").getValue(String.class);

                    etTitulo.setText(titulo);
                    etContenido.setText(contenido);
                    Toast.makeText(MainActivity.this, "Nota Cargada", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "Nota no encontrada", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // --- UPDATE (Actualizar) ---
    public void actualizarNota(View view) {
        String id = etNotaId.getText().toString();
        String titulo = etTitulo.getText().toString();
        String contenido = etContenido.getText().toString();

        if (id.isEmpty()) {
            Toast.makeText(this, "Debe ingresar un ID para actualizar", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> notaUpdates = new HashMap<>();
        notaUpdates.put("titulo", titulo);
        notaUpdates.put("contenido", contenido);

        baseDatos.child(id).updateChildren(notaUpdates)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(MainActivity.this, "Nota Actualizada", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(MainActivity.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // --- DELETE (Eliminar) ---
    public void eliminarNota(View view) {
        String id = etNotaId.getText().toString();

        if (id.isEmpty()) {
            Toast.makeText(this, "Debe ingresar un ID para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        baseDatos.child(id).removeValue()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(MainActivity.this, "Nota Eliminada", Toast.LENGTH_SHORT).show();
                        etNotaId.setText("");
                        etTitulo.setText("");
                        etContenido.setText("");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(MainActivity.this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
