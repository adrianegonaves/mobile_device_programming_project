// Usuario.java
package pdm.projeto.vivabemapp;

public class Usuario {
  // membros de dados diretos
  long mId;
  String mNome;
  String mEmail;
  String mSenha;

  /*
   * mId fica -1 antes de a linha existir
   */
  public Usuario(
      String pNome,
      String pEmail,
      String pSenha
  ) {
    this.mId = -1L;
    this.mNome = pNome;
    this.mEmail = pEmail;
    this.mSenha = pSenha;
  }//Usuario

  public Usuario(
      long pId,
      String pNome,
      String pEmail,
      String pSenha
  ) {
    this.mId = pId;
    this.mNome = pNome;
    this.mEmail = pEmail;
    this.mSenha = pSenha;
  }//Usuario
}//class Usuario