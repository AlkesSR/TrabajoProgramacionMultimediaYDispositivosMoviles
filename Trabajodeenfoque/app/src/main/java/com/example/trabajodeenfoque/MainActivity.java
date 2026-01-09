package com.example.trabajodeenfoque;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // Variables globales para los elementos
    EditText entradaValor;
    TextView textoResultado;
    RadioButton rbMetros, rbGramos, rbCelsius;
    Button btnCalc, btnBorrar, btnGuardar, btnVer;
    LinearLayout panelHistorial;
    ArrayList<String> datosGuardados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Enlazo el código con el diseño
        entradaValor = findViewById(R.id.caja_numero);
        textoResultado = findViewById(R.id.etiqueta_resultado);
        rbMetros = findViewById(R.id.rb_metros);
        rbGramos = findViewById(R.id.rb_gramos);
        rbCelsius = findViewById(R.id.rb_celsius);
        btnCalc = findViewById(R.id.btn_hacer_calculo);
        btnBorrar = findViewById(R.id.btn_limpiar);
        btnGuardar = findViewById(R.id.btn_guardar_local);
        btnVer = findViewById(R.id.btn_recuperar_dato);
        panelHistorial = findViewById(R.id.contenedor_historial);

        // BOTÓN CALCULAR: Conversiones
        btnCalc.setOnClickListener(v -> {
            String valorText = entradaValor.getText().toString();
            if (valorText.isEmpty()) {
                Toast.makeText(this, "Introduce un número", Toast.LENGTH_SHORT).show();
                return;
            }
            double num = Double.parseDouble(valorText);
            if (rbMetros.isChecked()) textoResultado.setText((num / 1000) + " KM");
            else if (rbGramos.isChecked()) textoResultado.setText((num / 1000) + " KG");
            else if (rbCelsius.isChecked()) textoResultado.setText(((num * 9 / 5) + 32) + " °F");
            else Toast.makeText(this, "Selecciona una unidad", Toast.LENGTH_SHORT).show();
        });

        // BOTÓN BORRAR: Los datos se borran, el historial y el valor que esté puesto
        btnBorrar.setOnClickListener(v -> {
            entradaValor.setText("");
            textoResultado.setText("Resultado");
            panelHistorial.removeAllViews();
        });

        // BOTÓN GUARDAR: Los datos se guardan
        btnGuardar.setOnClickListener(v -> {
            String actual = textoResultado.getText().toString();
            if (!actual.equals("Resultado")) {
                if (datosGuardados.size() >= 3) datosGuardados.remove(0);
                datosGuardados.add(actual);

                SharedPreferences prefs = getSharedPreferences("CalculadoraPrefs", Context.MODE_PRIVATE);
                prefs.edit().putString("ultima", actual).apply();
                Toast.makeText(this, "Guardado con éxito", Toast.LENGTH_SHORT).show();
            }
        });

        // BOTÓN VER: Recupera de la memoria
        btnVer.setOnClickListener(v -> {
            panelHistorial.removeAllViews();

            // LÍNEA NUEVA: Leemos de SharedPreferences
            SharedPreferences prefs = getSharedPreferences("CalculadoraPrefs", Context.MODE_PRIVATE);
            String ultimoDato = prefs.getString("ultima", "No hay datos guardados");

            // Actualizamos la lista
            if (!datosGuardados.contains(ultimoDato) && !ultimoDato.equals("No hay datos guardados")) {
                datosGuardados.add(ultimoDato);
            }

            // Sale el historial en la pantalla
            for (String dato : datosGuardados) {
                TextView fila = new TextView(this);
                fila.setText("• " + dato);
                fila.setTextColor(Color.BLACK);
                fila.setTextSize(20);
                fila.setPadding(0, 10, 0, 10);
                panelHistorial.addView(fila);
            }
        });
    }
}