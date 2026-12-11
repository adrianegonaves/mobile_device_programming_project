// SplashActivity.java
package pdm.projeto.vivabemapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Espera 2.5 segundos e avança para a app (login ou início)
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                boolean bLogged = SessionUtil.isLoggedIn(SplashActivity.this);
                Class<?> next;
                if (bLogged) {
                    next = MainActivity.class;
                } else {
                    next = OnboardingActivity.class;
                }
                Intent intent = new Intent(SplashActivity.this, next);
                startActivity(intent);
                finish(); // Impede voltar à splash ao clicar no botão "Retroceder"
            }
        }, 2500);//postDelayed
    }//onCreate
}//class SplashActivity