// MyProfileActivity.java
package pdm.projeto.vivabemapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MyProfileActivity extends AppCompatActivity {

    // membros de dados
    VivaBemUtil mUtil;
    DBPerfil mDB;
    TextView mTvUserName;
    TextView mTvCurrentDate;
    TextView mTvBirthValue;
    TextView mTvBloodValue;
    TextView mTvPlanValue;
    TextView mTvAllergyValue;
    TextView mTvConditionValue;
    Button mBtnEditProfile;
    Button mBtnAddContact;
    LinearLayout mLlContacts;
    TextView mTvNoContact;
    LinearLayout mCustomBottomNav;

    View.OnClickListener mBtnHandler = new View.OnClickListener() {
        @Override
        public void onClick(View pView) {
            boolean bEdit = pView.getId() == R.id.idBtnEditProfile;
            boolean bAddContact = pView.getId() == R.id.idBtnAddContact;

            if (bEdit) actionEditProfile();
            if (bAddContact) actionAddContact();
        }
    };//mBtnHandler

    void actionEditProfile() {
        Intent goForm = new Intent(
                MyProfileActivity.this,
                EditProfileActivity.class
        );
        startActivity(goForm);
    }//actionEditProfile

    void actionAddContact() {
        Intent goForm = new Intent(
                MyProfileActivity.this,
                AddContactActivity.class
        );
        startActivity(goForm);
    }//actionAddContact

    /*
    item Sair do menu de opções
    limpa a sessão e volta para o login
     */
    void actionExit() {
        SessionUtil.clearLogin(this);
        mUtil.fb(getString(R.string.str_msg_logout_ok));

        Intent goLogin = new Intent(this, LoginActivity.class);
        goLogin.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(goLogin);
        finish();
    }//actionExit

    void actionDeleteContact(Contato pC) {
        mDB.deleteContato(pC.mId);
        mUtil.fb(getString(R.string.str_msg_contact_deleted));
        showContatos();
    }//actionDeleteContact

    Perfil ensurePerfil() {
        Perfil p = mDB.selectPerfil();
        boolean bHas = p != null;
        if (bHas) {
            return p;
        }

        Perfil novo = new Perfil(
                getString(R.string.user_name),
                getString(R.string.str_value_birth),
                getString(R.string.str_value_blood),
                getString(R.string.str_value_plan),
                getString(R.string.str_value_allergy),
                getString(R.string.str_value_condition)
        );
        long id = mDB.insertPerfil(novo);
        boolean bSaved = id >= 0;
        if (bSaved) {
            novo.mId = id;
        }
        return novo;
    }//ensurePerfil

    void showPerfil() {
        boolean bReady = mDB != null && mTvUserName != null;
        if (!bReady) {
            return;
        }

        Perfil p = ensurePerfil();
        mTvUserName.setText(p.mNome);
        mTvBirthValue.setText(p.mNascimento);
        mTvBloodValue.setText(p.mSangue);
        mTvPlanValue.setText(p.mPlano);
        mTvAllergyValue.setText(p.mAlergia);
        mTvConditionValue.setText(p.mCondicao);
    }//showPerfil

    void showContatos() {
        boolean bReady = mDB != null && mLlContacts != null && mTvNoContact != null;
        if (!bReady) {
            return;
        }

        mLlContacts.removeAllViews();
        ArrayList<Contato> a = mDB.selectAllContatos();
        boolean bEmpty = a.isEmpty();
        if (bEmpty) {
            mTvNoContact.setVisibility(View.VISIBLE);
            return;
        }

        mTvNoContact.setVisibility(View.GONE);
        LayoutInflater linf = LayoutInflater.from(this);
        for (final Contato c : a) {
            View row = linf.inflate(R.layout.item_contact, mLlContacts, false);
            TextView tvName = row.findViewById(R.id.idTvContactName);
            TextView tvPhone = row.findViewById(R.id.idTvContactPhone);
            TextView tvRelation = row.findViewById(R.id.idTvContactRelation);
            ImageButton ibDelete = row.findViewById(R.id.idIbDeleteContact);

            tvName.setText(c.mNome);
            tvPhone.setText(c.mTelefone);
            tvRelation.setText(c.mParentesco);
            ibDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View pView) {
                    boolean bDelete = pView.getId() == R.id.idIbDeleteContact;
                    if (bDelete) actionDeleteContact(c);
                }
            });
            mLlContacts.addView(row);
        }
    }//showContatos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_my_profile);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.idClMyProfile), new androidx.core.view.OnApplyWindowInsetsListener() {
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
        showPerfil();
        showContatos();
    }//onResume

    @Override
    public boolean onCreateOptionsMenu(Menu pMenu) {
        MenuInflater minf = this.getMenuInflater();
        if (minf != null) {
            minf.inflate(R.menu.my_menu, pMenu);
        }
        return super.onCreateOptionsMenu(pMenu);
    }//onCreateOptionsMenu

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        boolean bExit = item.getItemId() == R.id.idMenuItemExit;
        if (bExit) actionExit();
        return super.onOptionsItemSelected(item);
    }//onOptionsItemSelected

    void init() {
        mUtil = new VivaBemUtil(this);
        mDB = new DBPerfil(this);

        mTvUserName = findViewById(R.id.idTvUserName);
        mTvCurrentDate = findViewById(R.id.idTvCurrentDate);
        mTvBirthValue = findViewById(R.id.idTvBirthValue);
        mTvBloodValue = findViewById(R.id.idTvBloodValue);
        mTvPlanValue = findViewById(R.id.idTvPlanValue);
        mTvAllergyValue = findViewById(R.id.idTvAllergyValue);
        mTvConditionValue = findViewById(R.id.idTvConditionValue);
        mBtnEditProfile = findViewById(R.id.idBtnEditProfile);
        mBtnAddContact = findViewById(R.id.idBtnAddContact);
        mLlContacts = findViewById(R.id.idLlContacts);
        mTvNoContact = findViewById(R.id.idTvNoContact);
        mCustomBottomNav = findViewById(R.id.idCustomBottomNav);

        Object[] aRelevant = {
                mTvUserName, mTvCurrentDate,
                mTvBirthValue, mTvBloodValue, mTvPlanValue,
                mTvAllergyValue, mTvConditionValue,
                mBtnEditProfile, mBtnAddContact,
                mLlContacts, mTvNoContact,
                mCustomBottomNav
        };

        for (Object o : aRelevant) {
            if (o == null) {
                mUtil.fb(getString(R.string.str_msg_null_object));
                finish();
                return;
            }
        }
        // mostra a data atual
        mTvCurrentDate.setText(mUtil.dataDeHoje());

        mBtnEditProfile.setOnClickListener(mBtnHandler);
        mBtnAddContact.setOnClickListener(mBtnHandler);
        BottomNav.setup(this, mCustomBottomNav, R.id.idNavProfile);
    }//init
}//class MyProfileActivity
