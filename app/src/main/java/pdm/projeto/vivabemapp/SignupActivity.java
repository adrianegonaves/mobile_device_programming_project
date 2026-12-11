// SignupActivity.java
package pdm.projeto.vivabemapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class SignupActivity extends AppCompatActivity {

    VivaBemUtil mUtil;
    DBUsuario mDBUsuario;
    DBPerfil mDBPerfil;
    EditText mEtName;
    EditText mEtEmail;
    EditText mEtPassword;
    EditText mEtPasswordConfirm;
    MaterialButton mBtnSignup;
    TextView mTvGoLogin;

    View.OnClickListener mClickHandler = new View.OnClickListener() {
        @Override
        public void onClick(View pView) {
            int id = pView.getId();
            if (id == R.id.idBtnSignup) {
                actionSignup();
                return;
            }
            if (id == R.id.idTvGoLogin) {
                finish();
            }
        }
    };//mClickHandler

    void syncPerfilNome(String pNome) {
        Perfil p = mDBPerfil.selectPerfil();
        if (p == null) {
            Perfil novo = new Perfil(pNome, "", "", "", "", "");
            mDBPerfil.insertPerfil(novo);
            return;
        }
        boolean bEmptyName = p.mNome.length() == 0;
        if (bEmptyName) {
            p.mNome = pNome;
            mDBPerfil.updatePerfil(p);
        }
    }//syncPerfilNome

    void actionSignup() {
        String nome = mEtName.getText().toString().trim();
        String email = mEtEmail.getText().toString().trim();
        String senha = mEtPassword.getText().toString();
        String confirmar = mEtPasswordConfirm.getText().toString();

        boolean bHasNome = nome.length() > 0;
        boolean bHasEmail = email.length() > 0;
        boolean bHasSenha = senha.length() > 0;
        if (!bHasNome || !bHasEmail || !bHasSenha) {
            mUtil.fb(getString(R.string.str_msg_fill_signup));
            return;
        }
        if (!senha.equals(confirmar)) {
            mUtil.fb(getString(R.string.str_msg_password_mismatch));
            return;
        }

        Usuario existente = mDBUsuario.selectByEmail(email);
        if (existente != null) {
            mUtil.fb(getString(R.string.str_msg_email_exists));
            return;
        }

        Usuario u = new Usuario(nome, email, senha);
        long id = mDBUsuario.insertUsuario(u);
        boolean bSaved = id >= 0;
        if (!bSaved) {
            mUtil.fb(getString(R.string.str_msg_signup_not_saved));
            return;
        }

        syncPerfilNome(nome);
        SessionUtil.saveLogin(this, email, nome);
        mUtil.fb(getString(R.string.str_msg_signup_ok));

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }//actionSignup

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.idClSignup), new androidx.core.view.OnApplyWindowInsetsListener() {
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
        mDBUsuario = new DBUsuario(this);
        mDBPerfil = new DBPerfil(this);

        mEtName = findViewById(R.id.idEtSignupName);
        mEtEmail = findViewById(R.id.idEtSignupEmail);
        mEtPassword = findViewById(R.id.idEtSignupPassword);
        mEtPasswordConfirm = findViewById(R.id.idEtSignupPasswordConfirm);
        mBtnSignup = findViewById(R.id.idBtnSignup);
        mTvGoLogin = findViewById(R.id.idTvGoLogin);

        Object[] aRelevant = {
                mEtName, mEtEmail, mEtPassword, mEtPasswordConfirm,
                mBtnSignup, mTvGoLogin
        };
        for (Object o : aRelevant) {
            if (o == null) {
                mUtil.fb(getString(R.string.str_msg_null_object));
                finish();
                return;
            }
        }

        mBtnSignup.setOnClickListener(mClickHandler);
        mTvGoLogin.setOnClickListener(mClickHandler);
    }//init
}//class SignupActivity