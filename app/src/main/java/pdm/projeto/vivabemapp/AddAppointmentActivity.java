// AddAppointmentActivity.java
package pdm.projeto.vivabemapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

import java.util.Calendar;

public class AddAppointmentActivity extends AppCompatActivity {

    public static final String KEY_SPECIALTY = "KEY_SPECIALTY";
    public static final String KEY_DOCTOR = "KEY_DOCTOR";
    public static final String KEY_PLACE = "KEY_PLACE";
    public static final String KEY_WHEN = "KEY_WHEN";

    // membros de dados
    VivaBemUtil mUtil;
    TextView mTvCurrentDate;
    DBConsultas mDB;
    Button mBtnSaveAppointment;
    EditText mEtSpecialty;
    EditText mEtDoctor;
    EditText mEtPlace;
    MaterialCardView mCardDate;
    TextView mTvDateValue;
    MaterialCardView mCardTime;
    TextView mTvTimeValue;
    LinearLayout mCustomBottomNav;
    TextView mTvUserName;

    int default_year, default_month, default_day;
    int default_hour = 8;
    int default_minute = 0;
    AmDate mDate;

    ActivityResultContract<Intent, ActivityResult> arcForGetDate =
            new ActivityResultContracts.StartActivityForResult();

    ActivityResultCallback<ActivityResult> arcbForGetDate =
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult o) {
                    boolean bConfirm = o.getResultCode() == RESULT_OK;
                    boolean bCancel = o.getResultCode() == RESULT_CANCELED;

                    if (bConfirm) {
                        Intent data = o.getData();
                        boolean bCanExtractYMD =
                                data != null
                                        && data.getExtras() != null
                                        && data.getExtras().containsKey(RespondYMD.KEY_Y)
                                        && data.getExtras().containsKey(RespondYMD.KEY_M)
                                        && data.getExtras().containsKey(RespondYMD.KEY_D);

                        if (bCanExtractYMD) {
                            int y = data.getIntExtra(RespondYMD.KEY_Y, default_year);
                            int m = data.getIntExtra(RespondYMD.KEY_M, default_month);
                            int d = data.getIntExtra(RespondYMD.KEY_D, default_day);
                            receiveDate(y, m, d);
                        }
                    }

                    if (bCancel) {
                        // a data no cartão permanece
                    }
                }
            };

    ActivityResultLauncher<Intent> arlForGetDate =
            registerForActivityResult(arcForGetDate, arcbForGetDate);

    ActivityResultContract<Intent, ActivityResult> arcForGetTime =
            new ActivityResultContracts.StartActivityForResult();

    ActivityResultCallback<ActivityResult> arcbForGetTime =
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult o) {
                    boolean bConfirm = o.getResultCode() == RESULT_OK;
                    boolean bCancel = o.getResultCode() == RESULT_CANCELED;

                    if (bConfirm) {
                        Intent data = o.getData();
                        boolean bCanExtractHM =
                                data != null
                                        && data.getExtras() != null
                                        && data.getExtras().containsKey(RespondTime.KEY_H)
                                        && data.getExtras().containsKey(RespondTime.KEY_MIN);

                        if (bCanExtractHM) {
                            int h = data.getIntExtra(RespondTime.KEY_H, default_hour);
                            int min = data.getIntExtra(RespondTime.KEY_MIN, default_minute);
                            receiveTime(h, min);
                        }
                    }

                    if (bCancel) {
                        // o horário no cartão permanece
                    }
                }
            };

    ActivityResultLauncher<Intent> arlForGetTime =
            registerForActivityResult(arcForGetTime, arcbForGetTime);

    View.OnClickListener mBtnHandler = new View.OnClickListener() {
        @Override
        public void onClick(View pView) {
            boolean bDate = pView.getId() == R.id.idCardAppointmentDate;
            boolean bTime = pView.getId() == R.id.idCardAppointmentTime;
            boolean bSave = pView.getId() == R.id.idBtnSaveAppointment;

            if (bDate) handleGetDate();
            if (bTime) handleGetTime();
            if (bSave) actionSaveAppointment();
        }
    };//mBtnHandler

    void actionSaveAppointment() {
        String specialty = mEtSpecialty.getText().toString().trim();
        boolean bHasSpecialty = specialty.length() > 0;
        if (!bHasSpecialty) {
            mUtil.fb(getString(R.string.str_msg_fill_specialty));
            return;
        }

        String doctor = mEtDoctor.getText().toString().trim();
        String place = mEtPlace.getText().toString().trim();
        String date = mTvDateValue.getText().toString().trim();
        String time = mTvTimeValue.getText().toString().trim();
        boolean bDatePicked = !date.equals(getString(R.string.str_pick_date));
        boolean bTimePicked = !time.equals(getString(R.string.str_pick_time));

        String when = "";
        if (bDatePicked && bTimePicked) {
            when = date + " " + time;
        } else if (bDatePicked) {
            when = date;
        } else if (bTimePicked) {
            when = time;
        }

        Consulta c = new Consulta(specialty, doctor, place, when);
        long id = mDB.insertConsulta(c);
        boolean bSaved = id >= 0;
        if (!bSaved) {
            mUtil.fb(getString(R.string.str_msg_appointment_not_saved));
            return;
        }

        mUtil.fb(getString(R.string.str_msg_appointment_saved));
        finish();
    }//actionSaveAppointment

    void handleGetDate() {
        Intent goRespondYMD = new Intent(
                AddAppointmentActivity.this,
                RespondYMD.class
        );
        arlForGetDate.launch(goRespondYMD);
    }//handleGetDate

    void receiveDate(int pY, int pM, int pD) {
        mDate = new AmDate(pY, pM, pD);
        mTvDateValue.setText(mDate.toString());
    }//receiveDate

    void handleGetTime() {
        Intent goRespondTime = new Intent(
                AddAppointmentActivity.this,
                RespondTime.class
        );
        arlForGetTime.launch(goRespondTime);
    }//handleGetTime

    void receiveTime(int pH, int pMin) {
        String hm = String.format("%02d:%02d", pH, pMin);
        mTvTimeValue.setText(hm);
    }//receiveTime

    void initDefaults() {
        Calendar c = Calendar.getInstance();
        default_year = c.get(Calendar.YEAR);
        default_month = c.get(Calendar.MONTH) + 1;
        default_day = c.get(Calendar.DAY_OF_MONTH);
    }//initDefaults

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_appointment);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.idClAddAppointment), new androidx.core.view.OnApplyWindowInsetsListener() {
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
    }//onResume

    void init() {
        mUtil = new VivaBemUtil(this);
        mDB = new DBConsultas(this);
        initDefaults();
        mTvCurrentDate = findViewById(R.id.idTvCurrentDate);
        mEtSpecialty = findViewById(R.id.idEtSpecialty);
        mEtDoctor = findViewById(R.id.idEtDoctor);
        mEtPlace = findViewById(R.id.idEtPlace);
        mCardDate = findViewById(R.id.idCardAppointmentDate);
        mTvDateValue = findViewById(R.id.idTvAppointmentDateValue);
        mCardTime = findViewById(R.id.idCardAppointmentTime);
        mTvTimeValue = findViewById(R.id.idTvAppointmentTimeValue);
        mBtnSaveAppointment = findViewById(R.id.idBtnSaveAppointment);
        mCustomBottomNav = findViewById(R.id.idCustomBottomNav);
        mTvUserName = findViewById(R.id.idTvUserName);


        Object[] aRelevant = {
                mEtSpecialty, mEtDoctor, mEtPlace,
                mCardDate, mTvDateValue,
                mCardTime, mTvTimeValue,
                mBtnSaveAppointment,
                mCustomBottomNav, mTvCurrentDate, mTvUserName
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
        // mostra a data atual
        mTvCurrentDate.setText(mUtil.dataDeHoje());

        mCardDate.setOnClickListener(mBtnHandler);
        mCardTime.setOnClickListener(mBtnHandler);
        mBtnSaveAppointment.setOnClickListener(mBtnHandler);
        BottomNav.setup(this, mCustomBottomNav, R.id.idNavAppointments);
    }//init
}//class AddAppointmentActivity
