// EditProfileActivity.java
package pdm.projeto.vivabemapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EditProfileActivity extends AppCompatActivity {

    VivaBemUtil mUtil;
    DBPerfil mDB;
    long mPerfilId = -1L;
    EditText mEtProfileName;
    EditText mEtBirth;
    EditText mEtBlood;
    EditText mEtPlan;
    EditText mEtAllergy;
    EditText mEtCondition;
    Button mBtnSaveProfile;
    LinearLayout mCustomBottomNav;

    View.OnClickListener mBtnHandler = new View.OnClickListener() {
        @Override
        public void onClick(View pView) {
            boolean bSave = pView.getId() == R.id.idBtnSaveProfile;
            if (bSave) actionSaveProfile();
        }
    };//mBtnHandler

    void actionSaveProfile() {
        String nome = mEtProfileName.getText().toString().trim();
        boolean bHasName = nome.length() > 0;
        if (!bHasName) {
            mUtil.fb(getString(R.string.str_msg_fill_profile_name));
            return;
        }

        Perfil p = new Perfil(
                mPerfilId,
                nome,
                mEtBirth.getText().toString().trim(),
                mEtBlood.getText().toString().trim(),
                mEtPlan.getText().toString().trim(),
                mEtAllergy.getText().toString().trim(),
                mEtCondition.getText().toString().trim()
        );

        boolean bUpdate = mPerfilId >= 0;
        boolean bSaved;
        if (bUpdate) {
            bSaved = mDB.updatePerfil(p) > 0;
        } else {
            long id = mDB.insertPerfil(p);
            bSaved = id >= 0;
        }

        if (!bSaved) {
            mUtil.fb(getString(R.string.str_msg_profile_not_saved));
            return;
        }

        mUtil.fb(getString(R.string.str_msg_profile_saved));
        finish();
    }//actionSaveProfile

    void fillForm(Perfil pP) {
        boolean bHas = pP != null;
        if (!bHas) {
            return;
        }
        mPerfilId = pP.mId;
        mEtProfileName.setText(pP.mNome);
        mEtBirth.setText(pP.mNascimento);
        mEtBlood.setText(pP.mSangue);
        mEtPlan.setText(pP.mPlano);
        mEtAllergy.setText(pP.mAlergia);
        mEtCondition.setText(pP.mCondicao);
    }//fillForm

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.idClEditProfile), new androidx.core.view.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            }
        });
        init();
    }//onCreate

    void init() {
        mUtil = new VivaBemUtil(this);
        mDB = new DBPerfil(this);

        mEtProfileName = findViewById(R.id.idEtProfileName);
        mEtBirth = findViewById(R.id.idEtBirth);
        mEtBlood = findViewById(R.id.idEtBlood);
        mEtPlan = findViewById(R.id.idEtPlan);
        mEtAllergy = findViewById(R.id.idEtAllergy);
        mEtCondition = findViewById(R.id.idEtCondition);
        mBtnSaveProfile = findViewById(R.id.idBtnSaveProfile);
        mCustomBottomNav = findViewById(R.id.idCustomBottomNav);

        Object[] aRelevant = {
                mEtProfileName, mEtBirth, mEtBlood,
                mEtPlan, mEtAllergy, mEtCondition,
                mBtnSaveProfile, mCustomBottomNav
        };

        for (Object o : aRelevant) {
            if (o == null) {
                mUtil.fb(getString(R.string.str_msg_null_object));
                finish();
                return;
            }
        }

        fillForm(mDB.selectPerfil());
        mBtnSaveProfile.setOnClickListener(mBtnHandler);
        BottomNav.setup(this, mCustomBottomNav, R.id.idNavProfile);
    }//init
}//class EditProfileActivity
