package cl.activafit.repository;

public class RepositoryException extends RuntimeException {
    public RepositoryException(String mensaje, Throwable causa) { super(mensaje, causa); }
    public RepositoryException(String mensaje) { super(mensaje); }
}
