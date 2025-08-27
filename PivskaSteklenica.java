public class PivskaSteklenica extends Steklenica {
    private final String znamka;
    private final double alkohol;   
    private double temperaturaC;    

    private static final double MIN_TEMP = -5.0;  
    private static final double MAX_TEMP = 60.0;  

   
    public PivskaSteklenica(double kapaciteta, String znamka, double alkohol, double temperaturaC) {
        super(kapaciteta, kapaciteta, false);
        if (znamka == null || znamka.isBlank()) {
            throw new IllegalArgumentException("Znamka piva ne sme biti prazna.");
        }
        if (alkohol < 0 || alkohol > 100) {
            throw new IllegalArgumentException("Odstotek alkohola mora biti v intervalu [0, 100] %.");
        }
        if (temperaturaC < MIN_TEMP || temperaturaC > MAX_TEMP) {
            throw new IllegalArgumentException(String.format(
                    "Nerealna začetna temperatura: %.1f °C (dovoljeno %.1f..%.1f °C).",
                    temperaturaC, MIN_TEMP, MAX_TEMP));
        }
        this.znamka = znamka.trim();
        this.alkohol = alkohol;
        this.temperaturaC = temperaturaC;
    }

    public String getZnamka() { return znamka; }
    public double getAlkohol() { return alkohol; }
    public double getTemperatura() { return temperaturaC; }

   
    public void spremeniTemperaturo(double deltaC) {
        double nova = this.temperaturaC + deltaC;
        if (nova < MIN_TEMP || nova > MAX_TEMP) {
            throw new IllegalArgumentException(String.format(
                "Temperatura po spremembi bi bila %.1f °C (dovoljeno %.1f..%.1f °C).",
                nova, MIN_TEMP, MAX_TEMP));
        }
        this.temperaturaC = nova;
    }

    @Override
    public String toString() {
        return String.format("PivskaSteklenica[%s, %.1f%%, %.1f °C] %.3f/%.3f L",
                znamka, alkohol, temperaturaC, getVolumen(), getKapaciteta());
    }
}