// AgendaAlarme.java
package pdm.projeto.vivabemapp;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import java.util.ArrayList;
import java.util.Calendar;

public class AgendaAlarme {
    public static final String STAMP = "@AgendaAlarme";
    public static final String CANAL = "canal_alarme_medicamento";
    public static final String KEY_ID = "KEY_ID";
    public static final String KEY_NOME = "KEY_NOME";
    public static final String KEY_DOSE = "KEY_DOSE";
    public static final String KEY_HORA = "KEY_HORA";

    Context mContext;

    public AgendaAlarme(Context pContext) {
        this.mContext = pContext;
    }//AgendaAlarme

    void criarCanal() {
        NotificationManager nm = mContext.getSystemService(NotificationManager.class);
        boolean bExiste = nm.getNotificationChannel(CANAL) != null;
        if (bExiste) return;

        NotificationChannel canal = new NotificationChannel(
                CANAL,
                mContext.getString(R.string.str_canal_alarme),
                NotificationManager.IMPORTANCE_HIGH
        );
        canal.setSound(null, null);
        canal.enableVibration(true);
        nm.createNotificationChannel(canal);
    }//criarCanal

    /*
    um alarme exato para este remédio
    se a hora de hoje já passou,
    o alarme fica para amanhã
    setRepeating não dispara à hora certa neste Android
     */
    void agendar(Medicamento pM) {
        boolean bHoraVazia = pM.mHora == null || pM.mHora.length() == 0;
        if (bHoraVazia) return;

        String[] partes = pM.mHora.split(":");
        boolean bFormato = partes.length == 2;
        if (!bFormato) return;

        try {
            int h = Integer.parseInt(partes[0]);
            int min = Integer.parseInt(partes[1]);

            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, h);
            c.set(Calendar.MINUTE, min);
            c.set(Calendar.SECOND, 0);
            c.set(Calendar.MILLISECOND, 0);

            boolean bPassou = c.getTimeInMillis() <= System.currentTimeMillis();
            if (bPassou) c.add(Calendar.DAY_OF_YEAR, 1);

            criarCanal();
            AlarmManager am = mContext.getSystemService(AlarmManager.class);
            PendingIntent pi = pendingDoAlarme(pM.mId, pM);
            am.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    c.getTimeInMillis(),
                    pi
            );
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
    }//agendar

    /*
    o mesmo request code de agendar,
    para o AlarmManager encontrar este remédio
     */
    void cancelar(long pId) {
        try {
            AlarmManager am = mContext.getSystemService(AlarmManager.class);
            PendingIntent pi = pendingDoAlarme(pId, null);
            am.cancel(pi);
        } catch (Exception e) {
            Log.e(STAMP, e.getMessage());
        }
    }//cancelar

    void agendarTodos() {
        DBMedicamentos db = new DBMedicamentos(mContext);
        ArrayList<Medicamento> a = db.selectAllMedicamentos();
        for (int i = 0; i < a.size(); i++) {
            agendar(a.get(i));
        }
    }//agendarTodos

    PendingIntent pendingDoAlarme(long pId, Medicamento pM) {
        Intent i = new Intent(mContext, AlarmeReceiver.class);
        boolean bTemDados = pM != null;
        if (bTemDados) {
            i.putExtra(KEY_ID, pM.mId);
            i.putExtra(KEY_NOME, pM.mNome);
            i.putExtra(KEY_DOSE, pM.mDosagem);
            i.putExtra(KEY_HORA, pM.mHora);
        }
        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(
                mContext,
                (int) pId,
                i,
                flags
        );
    }//pendingDoAlarme
}//class AgendaAlarme