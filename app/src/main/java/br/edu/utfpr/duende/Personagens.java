package br.edu.utfpr.duende;

public class Personagens {

    public static final String[] NOMES = {"Duende Soneca", "Duende Travesso", "Duende Guardião"};

    // Devolve a imagem de cada personagem pelo nome salvo na regra
    public static int imagem(String nome) {
        if (nome == null) return R.drawable.ic_duende_placeholder;
        if (nome.contains("Soneca")) return R.drawable.duende_soneca;
        if (nome.contains("Travesso")) return R.drawable.duende_travesso;
        if (nome.contains("Guardi")) return R.drawable.duende_guardiao;
        return R.drawable.ic_duende_placeholder;
    }
}
