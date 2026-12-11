// DBPerfil.java
package pdm.projeto.vivabemapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class DBPerfil extends SQLiteOpenHelper {
    public final static String DB_NAME = "PERFIL.DB";
    public final static int DB_VERSION = 1;
    public final static String TPERFIL = "tperfil";
    public final static String TCONTATOS = "tcontatos";
    public static final String STAMP = "@DBPerfil";

    public final static String CREATE_TABLE_TPERFIL =
            String.format(
                    "CREATE TABLE IF NOT EXISTS %s(" +
                            "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "cnome TEXT NOT NULL," +
                            "cnascimento TEXT NOT NULL," +
                            "csangue TEXT NOT NULL," +
                            "cplano TEXT NOT NULL," +
                            "calergia TEXT NOT NULL," +
                            "ccondicao TEXT NOT NULL" +
                            ");",
                    TPERFIL
            );

    public final static String CREATE_TABLE_TCONTATOS =
            String.format(
                    "CREATE TABLE IF NOT EXISTS %s(" +
                            "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "cnome TEXT NOT NULL," +
                            "ctelefone TEXT NOT NULL," +
                            "cparentesco TEXT NOT NULL" +
                            ");",
                    TCONTATOS
            );

    public final static String DROP_TABLE_TPERFIL =
            String.format("DROP TABLE IF EXISTS %s;", TPERFIL);
    public final static String DROP_TABLE_TCONTATOS =
            String.format("DROP TABLE IF EXISTS %s;", TCONTATOS);

    public DBPerfil(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }//DBPerfil

    /*
    onCreate cria a infraestrutura da base
    ou seja, cria todas as tabelas necessárias
    aqui precisamos de tperfil e tcontatos
     */
    @Override
    public void onCreate(SQLiteDatabase pDB) {
        // cria a(s) tabela(s)
        try {
            pDB.execSQL(CREATE_TABLE_TPERFIL);
            pDB.execSQL(CREATE_TABLE_TCONTATOS);
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
    }//onCreate

    /*
    onUpgrade deve:
    1) apagar a infraestrutura anterior
    2) reconstruir a nova versão das tabelas
     */
    @Override
    public void onUpgrade(SQLiteDatabase pDB, int pOldVersion, int pNewVersion) {
        if (pNewVersion > pOldVersion) {
            try {
                // apaga
                pDB.execSQL(DROP_TABLE_TPERFIL);
                pDB.execSQL(DROP_TABLE_TCONTATOS);

                // recria
                pDB.execSQL(CREATE_TABLE_TPERFIL);
                pDB.execSQL(CREATE_TABLE_TCONTATOS);
            } catch (Exception e) {
                Log.e(STAMP, e.getMessage());
            }
        }//if
    }//onUpgrade

    /*
    tenta inserir a única linha de Perfil
    e devolve o _id desse registro
     */
    long insertPerfil(Perfil pP) {
        long iWhereInserted = -1L;
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cvs = perfilValues(pP);
            /*
            devolve -1 se o insert falhar
            devolve >= 0 se o insert der certo
             */
            iWhereInserted = db.insert(TPERFIL, null, cvs);
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return iWhereInserted;
    }//insertPerfil

    /*
    mantém uma única linha de perfil
    e reescreve as colunas dela
     */
    int updatePerfil(Perfil pP) {
        int n = 0;
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            n = db.update(
                    TPERFIL,
                    perfilValues(pP),
                    "_id=?",
                    new String[]{String.valueOf(pP.mId)}
            );
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return n;
    }//updatePerfil

    ContentValues perfilValues(Perfil pP) {
        ContentValues cvs = new ContentValues();
        cvs.put("cnome", pP.mNome);
        cvs.put("cnascimento", pP.mNascimento);
        cvs.put("csangue", pP.mSangue);
        cvs.put("cplano", pP.mPlano);
        cvs.put("calergia", pP.mAlergia);
        cvs.put("ccondicao", pP.mCondicao);
        return cvs;
    }//perfilValues

    /*
    o perfil é uma linha
    devolve null quando tperfil está vazia
     */
    Perfil selectPerfil() {
        Perfil p = null;
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor c = db.query(
                    TPERFIL,
                    null,
                    null,
                    null,
                    null,
                    null,
                    "_id ASC"
            );
            boolean bMove = c.moveToFirst();
            if (bMove) {
                p = new Perfil(
                        c.getLong(c.getColumnIndexOrThrow("_id")),
                        c.getString(c.getColumnIndexOrThrow("cnome")),
                        c.getString(c.getColumnIndexOrThrow("cnascimento")),
                        c.getString(c.getColumnIndexOrThrow("csangue")),
                        c.getString(c.getColumnIndexOrThrow("cplano")),
                        c.getString(c.getColumnIndexOrThrow("calergia")),
                        c.getString(c.getColumnIndexOrThrow("ccondicao"))
                );
            }
            c.close();
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return p;
    }//selectPerfil

    /*
    tenta inserir um Contato novo
    na tabela tcontatos
    e devolve o _id desse registro
     */
    long insertContato(Contato pC) {
        long iWhereInserted = -1L;
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues cvs = new ContentValues();
            cvs.put("cnome", pC.mNome);
            cvs.put("ctelefone", pC.mTelefone);
            cvs.put("cparentesco", pC.mParentesco);
            /*
            devolve -1 se o insert falhar
            devolve >= 0 se o insert der certo
             */
            iWhereInserted = db.insert(TCONTATOS, null, cvs);
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return iWhereInserted;
    }//insertContato

    /*
    lê todas as linhas de tcontatos
    o _id mais recente primeiro
     */
    ArrayList<Contato> selectAllContatos() {
        ArrayList<Contato> a = new ArrayList<>();
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor c = db.query(
                    TCONTATOS,
                    null,
                    null,
                    null,
                    null,
                    null,
                    "_id DESC"
            );
            boolean bMove = c.moveToFirst();
            while (bMove) {
                a.add(new Contato(
                        c.getLong(c.getColumnIndexOrThrow("_id")),
                        c.getString(c.getColumnIndexOrThrow("cnome")),
                        c.getString(c.getColumnIndexOrThrow("ctelefone")),
                        c.getString(c.getColumnIndexOrThrow("cparentesco"))
                ));
                bMove = c.moveToNext();
            }
            c.close();
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return a;
    }//selectAllContatos

    /*
    apaga a linha cujo _id é pId
    devolve quantas linhas foram apagadas
     */
    int deleteContato(long pId) {
        int n = 0;
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            n = db.delete(
                    TCONTATOS,
                    "_id=?",
                    new String[]{String.valueOf(pId)}
            );
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return n;
    }//deleteContato
}//class DBPerfil
