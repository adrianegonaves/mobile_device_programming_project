// DBMedicamentos.java
package pdm.projeto.vivabemapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class DBMedicamentos extends SQLiteOpenHelper {
    public final static String DB_NAME = "MEDICAMENTOS.DB";
    public final static int DB_VERSION = 3;
    public final static String TMEDICAMENTOS = "tmedicamentos";
    public static final String STAMP = "@DBMedicamentos";

    public final static String CREATE_TABLE_TMEDICAMENTOS =
            String.format(
                    "CREATE TABLE IF NOT EXISTS %s(" +
                            "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "cnome TEXT NOT NULL," +
                            "cdose TEXT NOT NULL," +
                            "chora TEXT NOT NULL," +
                            "ctomado INTEGER NOT NULL" +
                            ");",
                    TMEDICAMENTOS
            );

    public final static String DROP_TABLE_TMEDICAMENTOS =
            String.format(
                    "DROP TABLE IF EXISTS %s;",
                    TMEDICAMENTOS
            );

    public DBMedicamentos(
            @Nullable Context context
    ) {
        super(
                context,
                DB_NAME,
                null,
                DB_VERSION
        );
    }//DBMedicamentos

    /*
    onCreate cria a infraestrutura da base
    ou seja, cria todas as tabelas necessárias
    aqui basta uma tabela (tmedicamentos)
     */
    @Override
    public void onCreate(SQLiteDatabase pDB) {
        // cria a(s) tabela(s)
        try {
            pDB.execSQL(CREATE_TABLE_TMEDICAMENTOS);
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
    public void onUpgrade(
            SQLiteDatabase pDB,
            int pOldVersion,
            int pNewVersion
    ) {
        if (pNewVersion > pOldVersion) {
            try {
                // apaga
                pDB.execSQL(DROP_TABLE_TMEDICAMENTOS);

                // recria
                pDB.execSQL(CREATE_TABLE_TMEDICAMENTOS);
            } catch (Exception e) {
                Log.e(STAMP, e.getMessage());
            }
        }//if
    }//onUpgrade

    /*
    tenta inserir um Medicamento novo
    na tabela tmedicamentos
    e devolve o _id desse registro
     */
    long insertMedicamento(Medicamento pM) {
        long iWhereInserted = -1L;

        try {
            SQLiteDatabase db = this.getWritableDatabase();

            ContentValues cvs = new ContentValues();
            int valor = 0;
            boolean bTomado = pM.mTomado;
            if (bTomado) {
                valor = 1;
            }

            cvs.put("cnome", pM.mNome);
            cvs.put("cdose", pM.mDosagem);
            cvs.put("chora", pM.mHora);
            cvs.put("ctomado", valor);

            /*
            devolve -1 se o insert falhar
            devolve >= 0 se o insert der certo
             */
            iWhereInserted = db.insert(
                    TMEDICAMENTOS,
                    null,
                    cvs
            );
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return iWhereInserted;
    }//insertMedicamento

    /*
    lê todas as linhas de tmedicamentos
    o _id mais recente primeiro
     */
    ArrayList<Medicamento> selectAllMedicamentos() {
        ArrayList<Medicamento> a = new ArrayList<>();

        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor c = db.query(
                    TMEDICAMENTOS,
                    null,
                    null,
                    null,
                    null,
                    null,
                    "_id DESC"
            );

            boolean bMove = c.moveToFirst();
            while (bMove) {
                long id = c.getLong(c.getColumnIndexOrThrow("_id"));
                String cnome = c.getString(c.getColumnIndexOrThrow("cnome"));
                String cdose = c.getString(c.getColumnIndexOrThrow("cdose"));
                String chora = c.getString(c.getColumnIndexOrThrow("chora"));
                boolean bTomado = c.getInt(c.getColumnIndexOrThrow("ctomado")) == 1;
                a.add(new Medicamento(id, chora, cnome, cdose, bTomado));
                bMove = c.moveToNext();
            }
            c.close();
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return a;
    }//selectAllMedicamentos

    /*
    ctomado é INTEGER
    1 quando o remédio foi tomado
    0 caso contrário
     */
    int updateTomado(long pId, boolean pTomado) {
        int n = 0;
        try {
            SQLiteDatabase db = this.getWritableDatabase();

            int valor = 0;
            boolean bTomado = pTomado;
            if (bTomado) {
                valor = 1;
            }

            ContentValues cvs = new ContentValues();
            cvs.put("ctomado", valor);

            n = db.update(
                    TMEDICAMENTOS,
                    cvs,
                    "_id=?",
                    new String[]{String.valueOf(pId)}
            );
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return n;
    }//updateTomado

    /*
    apaga a linha cujo _id é pId
    devolve quantas linhas foram apagadas
     */
    int deleteMedicamento(long pId) {
        int n = 0;
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            n = db.delete(
                    TMEDICAMENTOS,
                    "_id=?",
                    new String[]{String.valueOf(pId)}
            );
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return n;
    }//deleteMedicamento
}//class DBMedicamentos

