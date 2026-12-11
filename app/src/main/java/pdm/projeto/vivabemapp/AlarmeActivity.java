// AlarmeActivity.java
package pdm.projeto.vivabemapp;

import android.app.NotificationManager;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.content.Intent;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class AlarmeActivity extends AppCompatActivity {
    public static final String STAMP = "@AlarmeActivity";

    TextView mTvTime;
    TextView mTvName;
    TextView mTvDose;
    Button mBtnJaTomei;
    Button mBtnDispensar;
    MediaPlayer mPlayer;
    VivaBemUtil mUtil;
    DBMedicamentos mDB;
    long mId;
    String mNome;
    String mHora;

    View.OnClickListener mBtnHandler = new View.OnClickListener() {
        @Override
        public void onClick(View pView) {
            boolean bTomei = pView.getId() == R.id.idBtnJaTomei;
            boolean bDispensar = pView.getId() == R.id.idBtnDispensar;
            if (bTomei) actionJaTomei();
            if (bDispensar) actionDispensar();
        }
    };//mBtnHandler

    /*
    marca o ctomado e volta para a Hoje
     */
    void actionJaTomei() {
        marcarTomado();
        mUtil.fb(getString(R.string.str_msg_medicine_taken));

        Intent goHoje = new Intent(this, MainActivity.class);
        goHoje.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(goHoje);
        fecharAlarme();
    }//actionJaTomei

    void marcarTomado() {
        int n = mDB.updateTomado(mId, true);
        boolean bGravou = n > 0;
        if (bGravou) return;

        ArrayList<Medicamento> a = mDB.selectAllMedicamentos();
        for (int i = 0; i < a.size(); i++) {
            Medicamento med = a.get(i);
            boolean bNome = med.mNome != null && med.mNome.equals(mNome);
            boolean bHora = med.mHora != null && med.mHora.equals(mHora);
            if (bNome && bHora) {
                mDB.updateTomado(med.mId, true);
                return;
            }
        }
    }//marcarTomado

    void actionDispensar() {
        fecharAlarme();
    }//actionDispensar

    void fecharAlarme() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.cancel((int) mId);
        pararSom();
        finish();
    }//fecharAlarme

    void pararSom() {
        boolean bTemPlayer = mPlayer != null;
        if (!bTemPlayer) return;
        try {
            boolean bTocando = mPlayer.isPlaying();
            if (bTocando) mPlayer.stop();
            mPlayer.release();
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        mPlayer = null;
    }//pararSom

    /*
    toca o alarme do sistema em ciclo
    até a pessoa dispensar a tela
    USAGE_ALARM segue o volume do alarme
     */
    void tocarAlarme() {
        try {
            Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
            boolean bSemUri = uri == null;
            if (bSemUri) {
                uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            }

            mPlayer = new MediaPlayer();
            mPlayer.setDataSource(this, uri);
            AudioAttributes aa = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            mPlayer.setAudioAttributes(aa);
            mPlayer.setLooping(true);
            mPlayer.prepare();
            mPlayer.start();
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
    }//tocarAlarme

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_alarme);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), new androidx.core.view.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            }
        });
        init();
    }//onCreate

    @Override
    protected void onDestroy() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        boolean bTemId = mId > 0;
        if (nm != null && bTemId) nm.cancel((int) mId);
        pararSom();
        super.onDestroy();
    }//onDestroy

    void init() {
        mUtil = new VivaBemUtil(this);
        mDB = new DBMedicamentos(this);
        setShowWhenLocked(true);
        setTurnScreenOn(true);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        mTvTime = findViewById(R.id.idTvAlarmTime);
        mTvName = findViewById(R.id.idTvAlarmName);
        mTvDose = findViewById(R.id.idTvAlarmDose);
        mBtnJaTomei = findViewById(R.id.idBtnJaTomei);
        mBtnDispensar = findViewById(R.id.idBtnDispensar);

        Object[] aRelevant = {
                mTvTime, mTvName, mTvDose,
                mBtnJaTomei, mBtnDispensar
        };
        for (Object o : aRelevant) {
            if (o == null) {
                mUtil.fb(getString(R.string.str_msg_null_object));
                finish();
                return;
            }
        }

        boolean bTemId = getIntent() != null && getIntent().hasExtra(AgendaAlarme.KEY_ID);
        if (!bTemId) {
            mUtil.fb(getString(R.string.str_msg_null_object));
            finish();
            return;
        }

        mId = getIntent().getLongExtra(AgendaAlarme.KEY_ID, -1L);
        mNome = getIntent().getStringExtra(AgendaAlarme.KEY_NOME);
        String dose = getIntent().getStringExtra(AgendaAlarme.KEY_DOSE);
        mHora = getIntent().getStringExtra(AgendaAlarme.KEY_HORA);
        if (mNome == null) mNome = "";
        if (dose == null) dose = "";
        if (mHora == null) mHora = "";

        mTvTime.setText(mHora);
        mTvName.setText(mNome);
        mTvDose.setText(dose);
        mBtnJaTomei.setOnClickListener(mBtnHandler);
        mBtnDispensar.setOnClickListener(mBtnHandler);
        tocarAlarme();
    }//init
}//class AlarmeActivity
