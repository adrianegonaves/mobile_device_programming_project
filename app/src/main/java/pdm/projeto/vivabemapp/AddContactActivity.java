// AddContactActivity.java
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

public class AddContactActivity extends AppCompatActivity {

    VivaBemUtil mUtil;
    DBPerfil mDB;
    EditText mEtContactName;
    EditText mEtContactPhone;
    EditText mEtContactRelation;
    Button mBtnSaveContact;
    LinearLayout mCustomBottomNav;

    View.OnClickListener mBtnHandler = new View.OnClickListener() {
        @Override
        public void onClick(View pView) {
            boolean bSave = pView.getId() == R.id.idBtnSaveContact;
            if (bSave) actionSaveContact();
        }
    };//mBtnHandler

    void actionSaveContact() {
        String nome = mEtContactName.getText().toString().trim();
        String telefone = mEtContactPhone.getText().toString().trim();
        String parentesco = mEtContactRelation.getText().toString().trim();
        boolean bHasName = nome.length() > 0;
        boolean bHasPhone = telefone.length() > 0;
        if (!bHasName || !bHasPhone) {
            mUtil.fb(getString(R.string.str_msg_fill_contact));
            return;
        }

        Contato c = new Contato(nome, telefone, parentesco);
        long id = mDB.insertContato(c);
        boolean bSaved = id >= 0;
        if (!bSaved) {
            mUtil.fb(getString(R.string.str_msg_contact_not_saved));
            return;
        }

        mUtil.fb(getString(R.string.str_msg_contact_saved));
        finish();
    }//actionSaveContact

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_contact);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.idClAddContact), new androidx.core.view.OnApplyWindowInsetsListener() {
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

        mEtContactName = findViewById(R.id.idEtContactName);
        mEtContactPhone = findViewById(R.id.idEtContactPhone);
        mEtContactRelation = findViewById(R.id.idEtContactRelation);
        mBtnSaveContact = findViewById(R.id.idBtnSaveContact);
        mCustomBottomNav = findViewById(R.id.idCustomBottomNav);

        Object[] aRelevant = {
                mEtContactName, mEtContactPhone, mEtContactRelation,
                mBtnSaveContact, mCustomBottomNav
        };

        for (Object o : aRelevant) {
            if (o == null) {
                mUtil.fb(getString(R.string.str_msg_null_object));
                finish();
                return;
            }
        }

        mBtnSaveContact.setOnClickListener(mBtnHandler);
        BottomNav.setup(this, mCustomBottomNav, R.id.idNavProfile);
    }//init
}//class AddContactActivity
