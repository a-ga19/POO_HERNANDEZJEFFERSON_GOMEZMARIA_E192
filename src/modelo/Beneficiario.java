package modelo;

public class Beneficiario extends Persona {

    public static final int MAX_AYUDAS_MES = 5;

    private int ayudasMes;

    public Beneficiario(String documento, String nombre, String apellido, int edad, String direccion,
                        int ayudasMes) {

        super(documento, nombre, apellido, edad, direccion);
        setAyudasMes(ayudasMes);
    }

    @Override
    public String presentarse() {
        return "Hola, soy " + nombre + " " + apellido + ". Soy beneficiario de la fundación y este mes he recibido "
                + ayudasMes + " de " + MAX_AYUDAS_MES + " ayudas.";
    }

    public int getAyudasMes() {
        return ayudasMes;
    }

    // Las ayudas se recortan siempre al rango 0..5
    public void setAyudasMes(int ayudasMes) {
        this.ayudasMes = Math.max(0, Math.min(ayudasMes, MAX_AYUDAS_MES));
    }
}
