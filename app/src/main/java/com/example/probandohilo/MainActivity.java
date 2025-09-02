package com.example.probandohilo;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // === naming como en la referencia del inge ===
    private Button btnIniciarDescarga;      // id real en XML: btnDescarga
    private ProgressBar progressBarDescarga; // id real en XML: progBarArchivo
    private TextView tvEstadoDescarga;       // id real en XML: tvDescripcion

    private TextView tvPercent;              // si tienes el % en el centro (opcional)

    private final Handler handler = new Handler(Looper.getMainLooper());
    private volatile boolean estado = false; // true = en ejecución
    private Thread worker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // === referencias ===
        btnIniciarDescarga = findViewById(R.id.btnDescarga);
        progressBarDescarga = findViewById(R.id.progBarArchivo);
        tvEstadoDescarga = findViewById(R.id.tvDescripcion);

        // Si tienes un TextView con el porcentaje en el centro:
        tvPercent = findViewById(R.id.tvPercent); // si no existe, no pasa nada

        // Estado inicial y forzar modo determinado (evita que gire)
        progressBarDescarga.setIndeterminate(false);
        progressBarDescarga.setIndeterminateDrawable(null);
        progressBarDescarga.setMax(100);
        progressBarDescarga.setProgress(0);

        if (tvPercent != null) tvPercent.setText("0%");

        // Listener estilo de la referencia (inner class)
        btnIniciarDescarga.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (estado) return;      // evita doble clic
                estado = true;

                progressBarDescarga.setIndeterminate(false); // por si el tema lo cambia
                progressBarDescarga.setProgress(0);

                tvEstadoDescarga.setText(R.string.tv_iniciando_descarga); // o texto literal

                worker = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            for (int i = 1; i <= 100 && estado; i++) {
                                // Simulación de descarga
                                Thread.sleep(40);

                                final int p = i;
                                handler.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        progressBarDescarga.setProgress(p);
                                        if (tvPercent != null) tvPercent.setText(p + "%");
                                    }
                                });
                            }
                        } catch (InterruptedException ignored) {
                        }

                        // Estado final en UI
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                if (estado) {
                                    tvEstadoDescarga.setText("Descarga completada");
                                } else {
                                    tvEstadoDescarga.setText("Descarga cancelada");
                                }
                                btnIniciarDescarga.setEnabled(true);
                                estado = false;
                            }
                        });
                    }
                });

                btnIniciarDescarga.setEnabled(false);
                worker.start();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Limpieza
        estado = false;
        if (worker != null) worker.interrupt();
    }
}
