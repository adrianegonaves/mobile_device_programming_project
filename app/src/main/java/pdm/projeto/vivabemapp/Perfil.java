// Perfil.java
package pdm.projeto.vivabemapp;

public class Perfil {
    // membros de dados diretos
    long mId;
    String mNome;
    String mNascimento;
    String mSangue;
    String mPlano;
    String mAlergia;
    String mCondicao;

    /*
    mId fica -1 antes de a linha existir
     */
    public Perfil(
            String pNome,
            String pNascimento,
            String pSangue,
            String pPlano,
            String pAlergia,
            String pCondicao
    ) {
        this.mId = -1L;
        this.mNome = pNome;
        this.mNascimento = pNascimento;
        this.mSangue = pSangue;
        this.mPlano = pPlano;
        this.mAlergia = pAlergia;
        this.mCondicao = pCondicao;
    }//Perfil

    public Perfil(
            long pId,
            String pNome,
            String pNascimento,
            String pSangue,
            String pPlano,
            String pAlergia,
            String pCondicao
    ) {
        this.mId = pId;
        this.mNome = pNome;
        this.mNascimento = pNascimento;
        this.mSangue = pSangue;
        this.mPlano = pPlano;
        this.mAlergia = pAlergia;
        this.mCondicao = pCondicao;
    }//Perfil

    @Override
    public String toString() {
        return String.format(
                "%s - %s",
                this.mNome,
                this.mSangue
        );
    }//toString
}//class Perfil
