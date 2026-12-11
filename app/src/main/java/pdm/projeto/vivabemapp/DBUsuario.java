// DBUsuario.java
package pdm.projeto.vivabemapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

public class DBUsuario extends SQLiteOpenHelper {
  public final static String DB_NAME = "USUARIO.DB";
  public final static int DB_VERSION = 1;
  public final static String TUSUARIO = "tusuario";
  public static final String STAMP = "@DBUsuario";

  public final static String CREATE_TABLE_TUSUARIO =
      String.format(
          "CREATE TABLE IF NOT EXISTS %s(" +
              "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
              "cnome TEXT NOT NULL," +
              "cemail TEXT NOT NULL UNIQUE," +
              "csenha TEXT NOT NULL" +
              ");",
          TUSUARIO
      );

  public final static String DROP_TABLE_TUSUARIO =
      String.format("DROP TABLE IF EXISTS %s;", TUSUARIO);

  public DBUsuario(@Nullable Context context) {
    super(context, DB_NAME, null, DB_VERSION);
  }//DBUsuario

  @Override
  public void onCreate(SQLiteDatabase pDB) {
    try {
      pDB.execSQL(CREATE_TABLE_TUSUARIO);
    } catch (Exception e) {
      Log.e(STAMP, e.getMessage());
    }
  }//onCreate

  @Override
  public void onUpgrade(SQLiteDatabase pDB, int pOldVersion, int pNewVersion) {
    if (pNewVersion > pOldVersion) {
      try {
        pDB.execSQL(DROP_TABLE_TUSUARIO);
        pDB.execSQL(CREATE_TABLE_TUSUARIO);
      } catch (Exception e) {
        Log.e(STAMP, e.getMessage());
      }
    }//if
  }//onUpgrade

  /*
   * tenta inserir um utilizador novo
   * devolve o _id ou -1 se falhar (ex.: email duplicado)
   */
  long insertUsuario(Usuario pU) {
    long iWhereInserted = -1L;
    try {
      SQLiteDatabase db = this.getWritableDatabase();
      ContentValues cvs = new ContentValues();
      cvs.put("cnome", pU.mNome);
      cvs.put("cemail", pU.mEmail);
      cvs.put("csenha", pU.mSenha);
      iWhereInserted = db.insert(TUSUARIO, null, cvs);
    } catch (Exception e) {
      Log.e(STAMP, e.getMessage());
    }
    return iWhereInserted;
  }//insertUsuario

  /*
   * devolve o utilizador com este email
   * ou null se não existir
   */
  Usuario selectByEmail(String pEmail) {
    Usuario u = null;
    try {
      SQLiteDatabase db = this.getReadableDatabase();
      Cursor c = db.query(
          TUSUARIO,
          null,
          "cemail=?",
          new String[]{pEmail},
          null,
          null,
          "_id ASC"
      );
      boolean bMove = c.moveToFirst();
      if (bMove) {
        u = new Usuario(
            c.getLong(c.getColumnIndexOrThrow("_id")),
            c.getString(c.getColumnIndexOrThrow("cnome")),
            c.getString(c.getColumnIndexOrThrow("cemail")),
            c.getString(c.getColumnIndexOrThrow("csenha"))
        );
      }
      c.close();
    } catch (Exception e) {
      Log.e(STAMP, e.getMessage());
    }
    return u;
  }//selectByEmail

  /*
   * confirma email e palavra-passe
   */
  boolean validateLogin(String pEmail, String pSenha) {
    Usuario u = selectByEmail(pEmail);
    boolean bHas = u != null;
    if (!bHas) {
      return false;
    }
    return u.mSenha.equals(pSenha);
  }//validateLogin
}//class DBUsuario