// Medicamento.java
package pdm.projeto.vivabemapp;

public class Medicamento {
    // membros de dados diretos
    String mHora;
    String mNome;
    String mDosagem;
    boolean mTomado;

    long mId;

    /*
    constrói um remédio
    mId fica -1 antes de a linha existir
     */
    public Medicamento(
            long pId,
            String pHora,
            String pNome,
            String pDosagem,
            boolean pTomado
    ) {
        this.mId = pId;
        this.mHora = pHora;
        this.mNome = pNome;
        this.mDosagem = pDosagem;
        this.mTomado = pTomado;
    }//Medicamento

    @Override
    public String toString() {
        return String.format(
                "%s - %s - %s",
                this.mHora,
                this.mNome,
                this.mDosagem
        );
    }//toString
}//class Medicamento
