package com.duongpt.ipcclient;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.duongpt.ipcserver.ICalculator;

public class MainActivity extends AppCompatActivity {
    
    private ICalculator calculator;
    private ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            calculator = ICalculator.Stub.asInterface(iBinder);
            Log.i("checker", "onServiceConnected: ");
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            calculator = null;
            Log.i("checker", "onServiceDisconnected: ");

        }
    };
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        TextView textView = new TextView(this);
        Button button = new Button(this);
        button.setText("Add 5 + 3");

        button.setOnClickListener(v -> {
            try {
                if (calculator != null) {
                    int result = calculator.add(5, 3);
                    textView.setText("Result: " + result);
                } else {
                    textView.setText("Service not connected");
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });

        layout.addView(button);
        layout.addView(textView);
        setContentView(layout);

        Intent intent = new Intent("com.duongpt.ipcserver.RUN_SERVICE");
        intent.setPackage("com.duongpt.ipcserver");
        boolean isConnected = bindService(intent, serviceConnection, BIND_AUTO_CREATE);
        Log.i("checker", "bindService isConnected: " + isConnected);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unbindService(serviceConnection);
    }
}