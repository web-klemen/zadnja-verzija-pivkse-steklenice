public class Steklenica {
    private final double kapaciteta; 
    private double volumen;         
    private boolean odprta;          

    public Steklenica(double kapaciteta, double zacetniVolumen, boolean odprta) {
        if (kapaciteta <= 0) {
            throw new IllegalArgumentException("Kapaciteta mora biti > 0 L.");
        }
        if (zacetniVolumen < 0 || zacetniVolumen > kapaciteta) {
            throw new IllegalArgumentException("Začetni volumen mora biti v intervalu [0, kapaciteta].");
        }
        this.kapaciteta = kapaciteta;
        this.volumen = zacetniVolumen;
        this.odprta = odprta;
    }

    public Steklenica(double kapaciteta) { this(kapaciteta, 0.0, false); }

    public void odpri() {
        if (odprta) throw new IllegalStateException("Steklenica je že odprta.");
        odprta = true;
    }

    public void zapri() {
        if (!odprta) throw new IllegalStateException("Steklenica je že zaprta.");
        odprta = false;
    }

   
    public double napolni(double litri) {
        if (!odprta) throw new IllegalStateException("Steklenica je zaprta – pred polnjenjem jo odprite.");
        if (litri <= 0) throw new IllegalArgumentException("Količina za polnjenje mora biti > 0 L.");
        double prostor = kapaciteta - volumen;
        if (litri > prostor) {
            throw new IllegalStateException(String.format("Prelivanje: na voljo je le %.3f L prostora.", prostor));
        }
        volumen += litri;
        return litri;
    }

    
    public double izloci(double litri) {
        if (!odprta) throw new IllegalStateException("Steklenica je zaprta – pred izlivanjem jo odprite.");
        if (litri <= 0) throw new IllegalArgumentException("Količina za izlivanje mora biti > 0 L.");
        if (litri > volumen) {
            throw new IllegalStateException(String.format("Premalo tekočine: v steklenici je le %.3f L.", volumen));
        }
        volumen -= litri;
        return litri;
    }

    public boolean jeOdprta() { return odprta; }
    public double getKapaciteta() { return kapaciteta; }
    public double getVolumen()    { return volumen; }

    @Override
    public String toString() {
        return String.format("Steklenica %.3f/%.3f L (%s)",
                volumen, kapaciteta, odprta ? "odprta" : "zaprta");
    }
}