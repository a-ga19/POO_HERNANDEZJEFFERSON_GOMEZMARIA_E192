package modelo;

public class Colaborador extends Persona {

    public static final int MAX_HORAS_MES = 25;
    public static final int TARIFA_HORA = 55000;

    private int horasMes;
    private int meta;

    public Colaborador(String documento, String nombre, String apellido, int edad, String direccion, int horasMes, int meta) {

        super(documento, nombre, apellido, edad, direccion);
        setHorasMes(horasMes);
        this.meta = meta;
    }

    public double calcularBonificacion() {
        return horasMes * TARIFA_HORA;
    }

    @Override
    public String presentarse() {
        return "Hola, soy " + nombre + " " + apellido + ". Soy colaborador de la fundación: este mes llevo "
                + horasMes + " de " + MAX_HORAS_MES + " horas y mi meta es " + meta + ".";
    }

    public int getHorasMes() {
        return horasMes;
    }

    // Las horas se recortan siempre al rango 0..25
    public void setHorasMes(int horasMes) {
        this.horasMes = Math.max(0, Math.min(horasMes, MAX_HORAS_MES));
    }

    public int getMeta() {
        return meta;
    }

    public void setMeta(int meta) {
        this.meta = meta;
    }
}
