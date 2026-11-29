// MyMedicineActivity.java
package pdm.projeto.vivabemapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MyMedicineActivity extends AppCompatActivity {

    // menbros de dados
    VivaBemUtil mUtil;
    DBMedicamentos mDB;
    TextView mTvCurrentDate;
    Button mBtnAddMedicine;
    LinearLayout mLlMedicines;
    LinearLayout mCustomBottomNav;
    TextView mTvUserName;

    View.OnClickListener mBtnHandler = new View.OnClickListener() {
        @Override
        public void onClick(View pView) {
            boolean bAdd = pView.getId() == R.id.idBtnAddMedicine;
            if (bAdd) actionAddMedicine();
        }
    };//mBtnHandler

    void actionDeleteMedicine(Medicamento pM) {
        AgendaAlarme agenda = new AgendaAlarme(this);
        agenda.cancelar(pM.mId);
        mDB.deleteMedicamento(pM.mId);
        mUtil.fb(getString(R.string.str_msg_medicine_deleted));
        showMedicamentos();
    }//actionDeleteMedicine

    void actionAddMedicine() {
        Intent goForm = new Intent(
                MyMedicineActivity.this,
                AddMedicineActivity.class
        );
        startActivity(goForm);
    }//actionAddMedicine

    /*
    um cartão por linha de tmedicamentos
     */
    void showMedicamentos() {
        boolean bReady = mDB != null && mLlMedicines != null;
        if (!bReady) {
            return;
        }

        mLlMedicines.removeAllViews();
        ArrayList<Medicamento> a = mDB.selectAllMedicamentos();
        LayoutInflater linf = LayoutInflater.from(this);

        for (final Medicamento med : a) {
            View row = linf.inflate(R.layout.item_medicine, mLlMedicines, false);
            TextView tvNome = row.findViewById(R.id.idTvMedicineTime);
            TextView tvDose = row.findViewById(R.id.idTvMedicineDosage);
            Button btnHora = row.findViewById(R.id.idBtnTakeMedicine);
            ImageButton ibDelete = row.findViewById(R.id.idIbDeleteMedicine);

            tvNome.setText(med.mNome);
            tvDose.setText(med.mDosagem);
            btnHora.setText(med.mHora);

            ibDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View pView) {
                    boolean bDelete = pView.getId() == R.id.idIbDeleteMedicine;
                    if (bDelete) actionDeleteMedicine(med);
                }
            });
            mLlMedicines.addView(row);
        }
    }//showMedicamentos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_medicine);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.idClMyMedicines), new androidx.core.view.OnApplyWindowInsetsListener() {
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
    protected void onResume() {
        super.onResume();
        mTvUserName.setText(mUtil.nomeDoPerfil());
        showMedicamentos();
    }//onResume

    void init() {
        mUtil = new VivaBemUtil(this);
        mDB = new DBMedicamentos(this);

        mTvCurrentDate = findViewById(R.id.idTvCurrentDate);
        mBtnAddMedicine = findViewById(R.id.idBtnAddMedicine);
        mLlMedicines = findViewById(R.id.idLlMedicines);
        mCustomBottomNav = findViewById(R.id.idCustomBottomNav);
        mTvUserName = findViewById(R.id.idTvUserName);

        Object[] aRelevant = {
                mTvCurrentDate, mBtnAddMedicine,
                mLlMedicines,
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
        BottomNav.setup(this, mCustomBottomNav, R.id.idNavMedicines);
        mBtnAddMedicine.setOnClickListener(mBtnHandler);
    }//init
}//class MyMedicineActivity
