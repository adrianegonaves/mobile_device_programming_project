// Contato.java
package pdm.projeto.vivabemapp;

public class Contato {
    // membros de dados diretos
    long mId;
    String mNome;
    String mTelefone;
    String mParentesco;

    /*
    mId fica -1 antes de a linha existir
     */
    public Contato(
            String pNome,
            String pTelefone,
            String pParentesco
    ) {
        this.mId = -1L;
        this.mNome = pNome;
        this.mTelefone = pTelefone;
        this.mParentesco = pParentesco;
    }//Contato

    public Contato(
            long pId,
            String pNome,
            String pTelefone,
            String pParentesco
    ) {
        this.mId = pId;
        this.mNome = pNome;
        this.mTelefone = pTelefone;
        this.mParentesco = pParentesco;
    }//Contato

    @Override
    public String toString() {
        return String.format(
                "%s - %s - %s",
                this.mNome,
                this.mTelefone,
                this.mParentesco
        );
    }//toString
}//class Contato
