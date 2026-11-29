// MainActivity.java
package pdm.projeto.vivabemapp;

import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    // membros de dados
    TextView mTvCurrentDate;
    Button mBtnEmergency;
    LinearLayout mLlMedicinesToday;
    MaterialCardView mCardAppointment;
    TextView mTvAppointmentAlert;
    TextView mTvAppointmentDetails;
    TextView mTvAppointmentLocation;
    TextView mTvMedicineCounter;
    TextView mTvUserName;
    DBMedicamentos mDB;
    DBConsultas mDBConsultas;

    LinearLayout mCustomBottomNav;

    VivaBemUtil mUtil;
    AgendaAlarme mAgenda;
    boolean mJaPediuAlarme;

    ArrayList<Medicamento> mLista;

    View.OnClickListener mBtnClickHandler = new View.OnClickListener() {
        @Override
        public void onClick(View pView) {
            boolean bBtnEmergency = pView.getId() == R.id.idBtnEmergency;
            if (bBtnEmergency) {
                actionEmergency();
            }
        }
    };//mBtnClickHandler

    void actionEmergency() {
        String msg = String.format(
                "Botão de emergência clicado"
        );
        mUtil.fb(msg);
    }//actionEmergency

    void actionTakeMedicine(Medicamento pM) {
        boolean bNext = !pM.mTomado;
        mDB.updateTomado(pM.mId, bNext);
        mLista = mDB.selectAllMedicamentos();
        mostrarRemedioHoje();

        if (bNext) {
            mUtil.fb("Medicamento marcado como TOMADO!");
        } else {
            mUtil.fb("Medicamento desmarcado!");
        }
    }//actionTakeMedicine

    void aplicarEstado(View pRow, Medicamento pM) {
        MaterialCardView card = (MaterialCardView) pRow;
        RadioButton rb = pRow.findViewById(R.id.idRbMedicineCheck);
        Button btn = pRow.findViewById(R.id.idBtnTakeMedicine);

        boolean bTomado = pM.mTomado;
        if (bTomado) {
            btn.setText(R.string.play_medication_check);
            int corVerde = ContextCompat.getColor(this, R.color.accents_green);
            int corVerdeClaro = ContextCompat.getColor(this, R.color.accents_green_claro);
            btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(corVerde));
            card.setCardBackgroundColor(corVerdeClaro);
            card.setStrokeColor(corVerde);
            rb.setChecked(true);
            rb.setButtonDrawable(R.drawable.outline_check_circle_24);
            return;
        }

        btn.setText(R.string.play_medication_sound);
        int corBranco = ContextCompat.getColor(this, R.color.white);
        int corPrimary = ContextCompat.getColor(this, R.color.primary);
        int corGrey = ContextCompat.getColor(this, R.color.grey_3);
        btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(corPrimary));
        btn.setTextColor(corBranco);
        card.setCardBackgroundColor(corBranco);
        card.setStrokeColor(corGrey);
        rb.setChecked(false);
        rb.setButtonDrawable(R.drawable.outline_circle_24);
    }//aplicarEstado

    void atualizarContador() {
        if (mLista == null || mLista.isEmpty()) {
            mTvMedicineCounter.setText("0 de 0");
            return;
        }

        int totalMedicamentos = mLista.size();
        int tomados = 0;

        for (Medicamento med : mLista) {
            if (med.mTomado) {
                tomados++;
            }
        }

        String textoContador = tomados + " de " + totalMedicamentos;
        mTvMedicineCounter.setText(textoContador);
    }//atualizarContador

    /*
    um cartão por linha de tmedicamentos
     */
    void mostrarRemedioHoje() {
        boolean bReady = mLista != null && mLlMedicinesToday != null;
        if (!bReady) {
            return;
        }

        mLlMedicinesToday.removeAllViews();
        atualizarContador();

        boolean bEmpty = mLista.isEmpty();
        if (bEmpty) {
            return;
        }

        LayoutInflater linf = LayoutInflater.from(this);
        for (final Medicamento med : mLista) {
            View row = linf.inflate(R.layout.item_medicine_today, mLlMedicinesToday, false);
            TextView tvHora = row.findViewById(R.id.idTvMedicineTime);
            TextView tvNome = row.findViewById(R.id.idTvMedicineName);
            TextView tvDose = row.findViewById(R.id.idTvMedicineDosage);
            Button btnTomar = row.findViewById(R.id.idBtnTakeMedicine);

            tvHora.setText(med.mHora);
            tvNome.setText(med.mNome);
            tvDose.setText(med.mDosagem);
            aplicarEstado(row, med);

            btnTomar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View pView) {
                    boolean bTake = pView.getId() == R.id.idBtnTakeMedicine;
                    if (bTake) actionTakeMedicine(med);
                }
            });
            mLlMedicinesToday.addView(row);
        }
    }//mostrarRemedioHoje

    /*
    a primeira consulta preenche o cartão
    uma lista vazia esconde-o
     */
    void mostrarConsultaHoje() {
        boolean bReady = mDBConsultas != null && mCardAppointment != null;
        if (!bReady) {
            return;
        }

        ArrayList<Consulta> a = mDBConsultas.selectAllConsultas();
        boolean bEmpty = a.isEmpty();
        if (bEmpty) {
            mCardAppointment.setVisibility(View.GONE);
            return;
        }

        Consulta c = a.get(0);
        mCardAppointment.setVisibility(View.VISIBLE);
        mTvAppointmentAlert.setText(c.mSpecialty);
        mTvAppointmentDetails.setText(c.mWhen);
        mTvAppointmentLocation.setText(c.mPlace);
    }//mostrarConsultaHoje

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                new androidx.core.view.OnApplyWindowInsetsListener() {
                    @Override
                    public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                        Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                        v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                        return insets;
                    }
                }
        );

        init();
    }//onCreate

    @Override
    protected void onResume() {
        super.onResume();
        mTvUserName.setText(mUtil.nomeDoPerfil());
        mLista = mDB.selectAllMedicamentos();
        mostrarRemedioHoje();
        mostrarConsultaHoje();
        mAgenda.agendarTodos();
        pedirPermissoesDoAlarme();
    }//onResume

    void pedirPermissoesDoAlarme() {
        if (mJaPediuAlarme) return;
        mJaPediuAlarme = true;

        boolean bApi33 = Build.VERSION.SDK_INT >= 33;
        if (bApi33) {
            boolean bTem = ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED;
            if (!bTem) {
                requestPermissions(
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        1
                );
            }
        }

        boolean bApi34 = Build.VERSION.SDK_INT >= 34;
        if (bApi34) {
            NotificationManager nm = getSystemService(NotificationManager.class);
            boolean bTelaCheia = nm.canUseFullScreenIntent();
            if (!bTelaCheia) {
                Intent i = new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT);
                i.setData(Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        }
    }//pedirPermissoesDoAlarme

    void init() {
        mUtil = new VivaBemUtil(this);
        mDB = new DBMedicamentos(this);
        mDBConsultas = new DBConsultas(this);
        mAgenda = new AgendaAlarme(this);

        mTvCurrentDate = findViewById(R.id.idTvCurrentDate);
        mBtnEmergency = findViewById(R.id.idBtnEmergency);
        mLlMedicinesToday = findViewById(R.id.idLlMedicinesToday);
        mCardAppointment = findViewById(R.id.idCardAppointment);
        mTvAppointmentAlert = findViewById(R.id.idTvAppointmentAlert);
        mTvAppointmentDetails = findViewById(R.id.idTvAppointmentDetails);
        mTvAppointmentLocation = findViewById(R.id.idTvAppointmentLocation);
        mTvMedicineCounter = findViewById(R.id.idTvMedicineCounter);
        mCustomBottomNav = findViewById(R.id.idCustomBottomNav);
        mTvUserName = findViewById(R.id.idTvUserName);

        Object[] aRelevant = {
                mTvCurrentDate, mBtnEmergency,
                mLlMedicinesToday, mCardAppointment,
                mTvAppointmentAlert, mTvAppointmentDetails, mTvAppointmentLocation,
                mTvMedicineCounter,
                mCustomBottomNav, mTvUserName
        };

        for (Object o : aRelevant) {
            if (o == null) {
                String msg = String.format(
                        "Objeto relevante encontrado nulo!"
                );
                mUtil.fb(msg);
                finish();
                return;
            }
        }

        mTvCurrentDate.setText(mUtil.dataDeHoje());
        mBtnEmergency.setOnClickListener(mBtnClickHandler);
        BottomNav.setup(this, mCustomBottomNav, R.id.idNavHome);
    }//init
}//class MainActivity
