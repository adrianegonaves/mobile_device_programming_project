// VivaBemUtil.java
package pdm.projeto.vivabemapp;
import java.util.Calendar;

import android.app.Activity;
import android.widget.Toast;

public class VivaBemUtil {
    public static final String STAMP = "@VivaBemUtil";
    Activity mB;

    public VivaBemUtil(Activity pA){
        this.mB = pA;
    }//VivaBemUtil

    public void fb(String pMsg){
        Toast t = Toast.makeText(
                this.mB, // contexto
                pMsg, // mensagem
                Toast.LENGTH_SHORT // duração
        );
        t.show();
    }//fb

    /*
    nomes do dia e do mês em português
    Calendar.DAY_OF_WEEK começa em 1 (domingo)
    Calendar.MONTH começa em 0
     */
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

    /*
    o nome gravado em tperfil
    se essa linha não existir, usa a string user_name
     */
    public String nomeDoPerfil() {
        DBPerfil db = new DBPerfil(this.mB);
        Perfil p = db.selectPerfil();
        boolean bHas = p != null && p.mNome.length() > 0;
        if (bHas) {
            return p.mNome;
        }
        return this.mB.getString(R.string.user_name);
    }//nomeDoPerfil
}//class VivaBemUtil
