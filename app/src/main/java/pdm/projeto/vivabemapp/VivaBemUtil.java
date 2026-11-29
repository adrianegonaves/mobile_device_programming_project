package pdm.projeto.vivabemapp;
import java.util.Calendar;

import android.app.Activity;
import android.widget.Toast;

public class VivaBemUtil {
    public static final String STAMP = "@VivaBemUtil";
    Activity mB;

    public VivaBemUtil(Activity pA){
        this.mB = pA;
    }//

    public void fb(String pMsg){
        Toast t = Toast.makeText(
                this.mB, // context
                pMsg, // message
                Toast.LENGTH_SHORT // duration
        );
        t.show();
    }//fb

    public String dataDeHoje() {
        String[] dias = {
                "",
                "domingo",
                "segunda-feira",
                "terça-feira",
                "quarta-feira",
                "quinta-feira",
                "sexta-feira",
                "sábado"
        };
        String[] meses = {
                "janeiro", "fevereiro", "março", "abril",
                "maio", "junho", "julho", "agosto",
                "setembro", "outubro", "novembro", "dezembro"
        };

        Calendar c = Calendar.getInstance();
        String dia = dias[c.get(Calendar.DAY_OF_WEEK)];
        dia = dia.substring(0, 1).toUpperCase() + dia.substring(1);

        return String.format(
                "%s, %d de %s de %d",
                dia,
                c.get(Calendar.DAY_OF_MONTH),
                meses[c.get(Calendar.MONTH)],
                c.get(Calendar.YEAR)
        );
    }//dataDeHoje

    public String nomeDoPerfil() {
        DBPerfil db = new DBPerfil(this.mB);
        Perfil p = db.selectPerfil();
        boolean bHas = p != null && p.mNome.length() > 0;
        if (bHas) {
            return p.mNome;
        }
        return this.mB.getString(R.string.user_name);
    }//nomeDoPerfil

}
