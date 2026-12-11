// LoginActivity.java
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

public class LoginActivity extends AppCompatActivity {

    VivaBemUtil mUtil;
    DBUsuario mDB;
    EditText mEtEmail;
    EditText mEtPassword;
    MaterialButton mBtnLogin;
    TextView mTvGoSignup;

    View.OnClickListener mClickHandler = new View.OnClickListener() {
        @Override
        public void onClick(View pView) {
            int id = pView.getId();
            if (id == R.id.idBtnLogin) {
                actionLogin();
                return;
            }
            if (id == R.id.idTvGoSignup) {
                Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        }
    };//mClickHandler

    void actionLogin() {
        String email = mEtEmail.getText().toString().trim();
        String senha = mEtPassword.getText().toString();
        boolean bHasEmail = email.length() > 0;
        boolean bHasSenha = senha.length() > 0;
        if (!bHasEmail || !bHasSenha) {
            mUtil.fb(getString(R.string.str_msg_fill_login));
            return;
        }

        boolean bOk = mDB.validateLogin(email, senha);
        if (!bOk) {
            mUtil.fb(getString(R.string.str_msg_login_invalid));
            return;
        }

        Usuario u = mDB.selectByEmail(email);
        SessionUtil.saveLogin(this, u.mEmail, u.mNome);
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }//actionLogin

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.idClLogin), new androidx.core.view.OnApplyWindowInsetsListener() {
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
        mDB = new DBUsuario(this);

        mEtEmail = findViewById(R.id.idEtLoginEmail);
        mEtPassword = findViewById(R.id.idEtLoginPassword);
        mBtnLogin = findViewById(R.id.idBtnLogin);
        mTvGoSignup = findViewById(R.id.idTvGoSignup);

        Object[] aRelevant = {
                mEtEmail, mEtPassword, mBtnLogin, mTvGoSignup
        };
        for (Object o : aRelevant) {
            if (o == null) {
                mUtil.fb(getString(R.string.str_msg_null_object));
                finish();
                return;
            }
        }

        mBtnLogin.setOnClickListener(mClickHandler);
        mTvGoSignup.setOnClickListener(mClickHandler);
    }//init
}//class LoginActivity