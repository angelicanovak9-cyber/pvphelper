package pl.pvphelper;

public enum Mode {
    NORMAL("Normalny", "Czerwona kropka: w zasiegu, celujesz w gracza, atak naladowany."),
    CRIT("Kryty", "Czerwona kropka tylko gdy spadasz i trafisz krytyka (bez sprintu)."),
    ZONE("Strefa", "Bij na krawedzi zasiegu; strzalki trzymaja Cie na tym dystansie."),
    DEFENSE("Obrona", "Strzalki odsuwaja Cie poza zasieg; kropka tylko okazyjnie.");

    public final String label;
    public final String description;

    Mode(String label, String description) {
        this.label = label;
        this.description = description;
    }
}
