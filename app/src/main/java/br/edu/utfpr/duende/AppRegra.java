package br.edu.utfpr.duende;

public class AppRegra {
    private int id;
    private String packageName;
    private String appName;
    private int limiteMinutos;
    private String personagem;
    private boolean ativo;

    public AppRegra() {
    }

    public AppRegra(int id, String packageName, String appName, int limiteMinutos, String personagem, boolean ativo) {
        this.id = id;
        this.packageName = packageName;
        this.appName = appName;
        this.limiteMinutos = limiteMinutos;
        this.personagem = personagem;
        this.ativo = ativo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }

    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }

    public int getLimiteMinutos() { return limiteMinutos; }
    public void setLimiteMinutos(int limiteMinutos) { this.limiteMinutos = limiteMinutos; }

    public String getPersonagem() { return personagem; }
    public void setPersonagem(String personagem) { this.personagem = personagem; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
