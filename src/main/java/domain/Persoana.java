package domain;

public class Persoana extends User {
    private String nume;
    private String prenume;
    private String dataNasterii;
    private String ocupatie;
    private int nivelEmpatie;

    public Persoana(String username, String email, String password, String nume, String prenume,
                    String dataNasterii, String ocupatie, int nivelEmpatie) {
        super(username, email, password);
        this.nume = nume;
        this.prenume = prenume;
        this.dataNasterii = dataNasterii;
        this.ocupatie = ocupatie;
        this.nivelEmpatie = nivelEmpatie;
    }


    public String getNume() { return nume; }
    public String getPrenume() { return prenume; }
    public String getDataNasterii() { return dataNasterii; }
    public String getOcupatie() { return ocupatie; }
    public int getNivelEmpatie() { return nivelEmpatie; }


    @Override
    public String toString() {
        return "Persoana{ID=" + getId() +
                ", user='" + getUsername() +
                "', nume='" + nume + " " + prenume +
                "', ocupatie='" + ocupatie +
                "', empatie=" + nivelEmpatie + "}";
    }
}
