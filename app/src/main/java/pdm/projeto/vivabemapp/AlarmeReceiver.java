// AlarmeReceiver.java
package pdm.projeto.vivabemapp;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

public class AlarmeReceiver extends BroadcastReceiver {

    /*
    o sistema abre a AlarmeActivity
    pelo intent de tela inteira
    e o mesmo remédio fica marcado
    para o dia seguinte
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        boolean bTemId = intent != null && intent.hasExtra(AgendaAlarme.KEY_ID);
        if (!bTemId) return;

        long id = intent.getLongExtra(AgendaAlarme.KEY_ID, -1L);
        String nome = intent.getStringExtra(AgendaAlarme.KEY_NOME);
        String dose = intent.getStringExtra(AgendaAlarme.KEY_DOSE);
        String hora = intent.getStringExtra(AgendaAlarme.KEY_HORA);
        if (nome == null) nome = "";
        if (dose == null) dose = "";
        if (hora == null) hora = "";

        AgendaAlarme agenda = new AgendaAlarme(context);
        agenda.criarCanal();

        Intent go = new Intent(context, AlarmeActivity.class);
        go.putExtra(AgendaAlarme.KEY_ID, id);
        go.putExtra(AgendaAlarme.KEY_NOME, nome);
        go.putExtra(AgendaAlarme.KEY_DOSE, dose);
        go.putExtra(AgendaAlarme.KEY_HORA, hora);
        go.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;
        PendingIntent piActivity = PendingIntent.getActivity(
                context,
                (int) id,
                go,
                flags
        );

        String texto = nome;
        boolean bTemDose = dose.length() > 0;
        if (bTemDose) {
            texto = context.getString(R.string.str_notification_medicine_detail, nome, dose);
        }

        NotificationCompat.Builder nb = new NotificationCompat.Builder(context, AgendaAlarme.CANAL);
        nb.setSmallIcon(R.drawable.ic_pill);
        nb.setContentTitle(context.getString(R.string.str_hora_do_remedio));
        nb.setContentText(texto);
        nb.setCategory(NotificationCompat.CATEGORY_ALARM);
        nb.setPriority(NotificationCompat.PRIORITY_MAX);
        nb.setVisibility(NotificationCompat.VISIBILITY_PUBLIC);
        nb.setFullScreenIntent(piActivity, true);
        nb.setContentIntent(piActivity);
        nb.setOngoing(true);
        nb.setAutoCancel(false);

        NotificationManager nm = context.getSystemService(NotificationManager.class);
        nm.notify((int) id, nb.build());

        Medicamento m = new Medicamento(id, hora, nome, dose, false);
        agenda.agendar(m);
    }//onReceive
}//class AlarmeReceiver
