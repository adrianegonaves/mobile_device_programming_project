// BootAlarme.java
package pdm.projeto.vivabemapp;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootAlarme extends BroadcastReceiver {

    /*
    os alarmes se perdem quando o celular reinicia
    este receiver volta a marcá-los
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        boolean bBoot = intent != null
                && Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction());
        if (!bBoot) return;

        AgendaAlarme agenda = new AgendaAlarme(context);
        agenda.agendarTodos();
    }//onReceive
}//class BootAlarme
