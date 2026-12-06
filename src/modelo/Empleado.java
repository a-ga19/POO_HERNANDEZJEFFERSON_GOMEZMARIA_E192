package modelo;

public class Empleado extends Persona {

    public static final String[] HORARIOS = {"8-5 pm", "2-11 pm"};

    private double salario;
    private String cargo;
    private String horario;

    public Empleado(String documento, String nombre, String apellido, int edad, String direccion,
                    double salario, String cargo, String horario) {

        super(documento, nombre, apellido, edad, direccion);
        this.salario = salario;
        this.cargo = cargo;
        this.horario = horario;
    }

    @Override
    public String presentarse() {
        return "Hola, soy " + nombre + " " + apellido + ". Soy empleado de la fundación y trabajo como "
                + cargo + " en el horario " + horario + ".";
    }

    public double getSalario() {
        return salario;
    }

    public void setSalario(double salario) {
        this.salario = salario;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }
}
