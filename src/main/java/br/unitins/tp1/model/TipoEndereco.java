package br.unitins.tp1.model;

public enum TipoEndereco {
    CASA(1, "Casa"),
    TRABALHO(2, "Trabalho"),
    OUTRO(3, "Outro");

    private final int ID;
    private final String LABEL;

    TipoEndereco(int id, String label) {
        this.ID = id;
        this.LABEL = label;
    }

    public static TipoEndereco valueOf(int id) {
        for (TipoEndereco tipo : TipoEndereco.values()) {
            if (tipo.ID == id) {
                return tipo;
            }
        }
        return null;
    }

    public static void imprimirTodos() {
        System.out.println("*** Tipos de Endereço ***");
        for (TipoEndereco tipo : TipoEndereco.values()) {
            System.out.println("[" + tipo.ID + "] - " + tipo.LABEL);
        }
    }

    public int getID() { return ID; }
    public String getLABEL() { return LABEL; }
}
