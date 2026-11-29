// DBConsultas.java
package pdm.projeto.vivabemapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class DBConsultas extends SQLiteOpenHelper {
    public final static String DB_NAME = "CONSULTAS.DB";
    public final static int DB_VERSION = 1;
    public final static String TCONSULTAS = "tconsultas";
    public static final String STAMP = "@DBConsultas";

    public final static String CREATE_TABLE_TCONSULTAS =
            String.format(
                    "CREATE TABLE IF NOT EXISTS %s(" +
                            "_id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "cspecialty TEXT NOT NULL," +
                            "cdoctor TEXT NOT NULL," +
                            "cplace TEXT NOT NULL," +
                            "cwhen TEXT NOT NULL" +
                            ");",
                    TCONSULTAS
            );

    public final static String DROP_TABLE_TCONSULTAS =
            String.format(
                    "DROP TABLE IF EXISTS %s;",
                    TCONSULTAS
            );

    public DBConsultas(
            @Nullable Context context
    ) {
        super(
                context,
                DB_NAME,
                null,
                DB_VERSION
        );
    }//DBConsultas

    /*
    onCreate cria a infraestrutura da base
    ou seja, cria todas as tabelas necessárias
    aqui basta uma tabela (tconsultas)
     */
    @Override
    public void onCreate(SQLiteDatabase pDB) {
        // cria a(s) tabela(s)
        try {
            pDB.execSQL(CREATE_TABLE_TCONSULTAS);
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
                pDB.execSQL(DROP_TABLE_TCONSULTAS);

                // recria
                pDB.execSQL(CREATE_TABLE_TCONSULTAS);
            } catch (Exception e) {
                Log.e(STAMP, e.getMessage());
            }
        }//if
    }//onUpgrade

    /*
    tenta inserir uma Consulta nova
    na tabela tconsultas
    e devolve o _id desse registro
     */
    long insertConsulta(Consulta pC) {
        long iWhereInserted = -1L;

        try {
            SQLiteDatabase db = this.getWritableDatabase();

            ContentValues cvs = new ContentValues();
            cvs.put("cspecialty", pC.mSpecialty);
            cvs.put("cdoctor", pC.mDoctor);
            cvs.put("cplace", pC.mPlace);
            cvs.put("cwhen", pC.mWhen);

            /*
            devolve -1 se o insert falhar
            devolve >= 0 se o insert der certo
             */
            iWhereInserted = db.insert(
                    TCONSULTAS,
                    null,
                    cvs
            );
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return iWhereInserted;
    }//insertConsulta

    /*
    lê todas as linhas de tconsultas
    o _id mais recente primeiro
     */
    ArrayList<Consulta> selectAllConsultas() {
        ArrayList<Consulta> a = new ArrayList<>();

        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor c = db.query(
                    TCONSULTAS,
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
                String specialty = c.getString(c.getColumnIndexOrThrow("cspecialty"));
                String doctor = c.getString(c.getColumnIndexOrThrow("cdoctor"));
                String place = c.getString(c.getColumnIndexOrThrow("cplace"));
                String when = c.getString(c.getColumnIndexOrThrow("cwhen"));
                a.add(new Consulta(id, specialty, doctor, place, when));
                bMove = c.moveToNext();
            }
            c.close();
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return a;
    }//selectAllConsultas

    /*
    apaga a linha cujo _id é pId
    devolve quantas linhas foram apagadas
     */
    int deleteConsulta(long pId) {
        int n = 0;
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            n = db.delete(
                    TCONSULTAS,
                    "_id=?",
                    new String[]{String.valueOf(pId)}
            );
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
        return n;
    }//deleteConsulta
}//class DBConsultas
