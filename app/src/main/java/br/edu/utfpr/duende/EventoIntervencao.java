package br.edu.utfpr.duende;

public class EventoIntervencao {
    private int id;
    private String appName;
    private String dataHora;
    private int minutosUsados;
    private String personagem;
    private String acaoUsuario;

    public EventoIntervencao() {
    }

    public EventoIntervencao(int id, String appName, String dataHora, int minutosUsados, String personagem, String acaoUsuario) {
        this.id = id;
        this.appName = appName;
        this.dataHora = dataHora;
        this.minutosUsados = minutosUsados;
        this.personagem = personagem;
        this.acaoUsuario = acaoUsuario;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAppName() { return appName; }
    public void setAppName(String appName) { this.appName = appName; }

    public String getDataHora() { return dataHora; }
    public void setDataHora(String dataHora) { this.dataHora = dataHora; }

    public int getMinutosUsados() { return minutosUsados; }
    public void setMinutosUsados(int minutosUsados) { this.minutosUsados = minutosUsados; }

    public String getPersonagem() { return personagem; }
    public void setPersonagem(String personagem) { this.personagem = personagem; }

    public String getAcaoUsuario() { return acaoUsuario; }
    public void setAcaoUsuario(String acaoUsuario) { this.acaoUsuario = acaoUsuario; }
}
