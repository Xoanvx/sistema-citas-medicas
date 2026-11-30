package pe.edu.utp.citasmedicas.excepcion;

import org.springframework.http.HttpStatus;

public class ExcepcionDominio extends RuntimeException {

    private final HttpStatus estado;

    public ExcepcionDominio(HttpStatus estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    public HttpStatus getEstado() {
        return estado;
    }
}
