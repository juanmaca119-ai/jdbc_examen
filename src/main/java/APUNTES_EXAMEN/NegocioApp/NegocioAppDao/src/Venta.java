package APUNTES_EXAMEN.NegocioApp.NegocioAppDao.src;

public class Venta {
    private int id;
    private String fecha;
    private int codigoProducto;

    // Constructores
    public Venta() {}

    public Venta(int id,String fecha,int codigoProducto) {
        this.id = id;
        this.fecha=fecha;
        this.codigoProducto=codigoProducto;
      }
    public Venta(int codigoProducto) {
        this.codigoProducto=codigoProducto;
    }


    // Getters y setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getCodigoProducto() {
        return codigoProducto;
    }

    public void setCodigoProducto(int codigoProducto) {
        this.codigoProducto = codigoProducto;
    }

    @Override
    public String toString() {
        return id +" - " + fecha +
                " - " + codigoProducto ;
    }
}
