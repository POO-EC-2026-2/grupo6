package tests;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class TesteGson {

    public static void main(String[] args) {
        String json = "{\"titulo\":\"Dom Casmurro\",\"autor\":\"Machado de Assis\",\"ano\":1899}";

        JsonObject dados = JsonParser.parseString(json).getAsJsonObject();

        String titulo = dados.get("titulo").getAsString();
        String autor = dados.get("autor").getAsString();
        int ano = dados.get("ano").getAsInt();

        if (!"Dom Casmurro".equals(titulo) || !"Machado de Assis".equals(autor) || ano != 1899) {
            throw new AssertionError("Falha na leitura do JSON.");
        }

        System.out.println("THEORIA - TESTE GSON");
        System.out.println("--------------------------");
        System.out.println("Título: " + titulo);
        System.out.println("Autor: " + autor);
        System.out.println("Ano: " + ano);
        System.out.println("--------------------------");
        System.out.println("TESTE APROVADO!");
    }
}
