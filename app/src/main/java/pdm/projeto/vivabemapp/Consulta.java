// Consulta.java
package pdm.projeto.vivabemapp;

public class Consulta {
    // membros de dados diretos
    long mId;
    String mSpecialty;
    String mDoctor;
    String mPlace;
    String mWhen;

    /*
    mId fica -1 antes de a linha existir
     */
    public Consulta(
            String pSpecialty,
            String pDoctor,
            String pPlace,
            String pWhen
    ) {
        this.mId = -1L;
        this.mSpecialty = pSpecialty;
        this.mDoctor = pDoctor;
        this.mPlace = pPlace;
        this.mWhen = pWhen;
    }//Consulta

    public Consulta(
            long pId,
            String pSpecialty,
            String pDoctor,
            String pPlace,
            String pWhen
    ) {
        this.mId = pId;
        this.mSpecialty = pSpecialty;
        this.mDoctor = pDoctor;
        this.mPlace = pPlace;
        this.mWhen = pWhen;
    }//Consulta

    @Override
    public String toString() {
        return String.format(
                "%s - %s - %s",
                this.mSpecialty,
                this.mDoctor,
                this.mWhen
        );
    }//toString
}//class Consulta
