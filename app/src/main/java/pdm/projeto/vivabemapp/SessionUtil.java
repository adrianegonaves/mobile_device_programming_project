// SessionUtil.java
package pdm.projeto.vivabemapp;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionUtil {
  public static final String PREFS = "vivabem_session";
  public static final String KEY_EMAIL = "key_email";
  public static final String KEY_NOME = "key_nome";

  public static void saveLogin(Context pCtx, String pEmail, String pNome) {
    SharedPreferences sp = pCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    sp.edit()
        .putString(KEY_EMAIL, pEmail)
        .putString(KEY_NOME, pNome)
        .apply();
  }//saveLogin

  public static boolean isLoggedIn(Context pCtx) {
    SharedPreferences sp = pCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    String email = sp.getString(KEY_EMAIL, "");
    return email.length() > 0;
  }//isLoggedIn

  public static void clearLogin(Context pCtx) {
    SharedPreferences sp = pCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    sp.edit().clear().apply();
  }//clearLogin
}//class SessionUtil