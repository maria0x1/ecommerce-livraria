package br.unitins.tp1.model;

public enum StatusCatalogo {
    RASCUNHO(1, "Rascunho"),
    PUBLICADO(2, "Publicado"),
    INATIVO(3, "Inativo");

    private final int ID;
    private final String LABEL;

    StatusCatalogo(int id, String label) {
        this.ID = id;
        this.LABEL = label;
    }

    public static StatusCatalogo valueOf(int id) {
        for (StatusCatalogo status : StatusCatalogo.values()) {
            if (status.ID == id) {
                return status;
            }
        }
        return null;
    }

    public static void imprimirTodos() {
        System.out.println("*** Status do Catalogo ***");
        for (StatusCatalogo status : StatusCatalogo.values()) {
            System.out.println("[" + status.ID + "] - " + status.LABEL);
        }
    }

    public int getID() {
        return ID;
    }

    public String getLABEL() {
        return LABEL;
    }
}
