package dao;

import interfaces.CategoriaInterface;
import interfaces.ConsultaInterface;
import interfaces.DashboardInterface;
import interfaces.LectorInterface;
import interfaces.LibroInterface;
import interfaces.LoginInterface;
import interfaces.PrestamoInterface;
import interfaces.ReporteInterface;

/**
 * Fabrica abstracta de DAOs (Patron Abstract Factory) para BiblioSystem.
 * Implementa exclusivamente el motor MySQL 8 utilizado por el proyecto.
 */
public abstract class DAOFactory {

    public static final int MYSQL = 1;

    public abstract String getMotorNombre();

    public abstract LoginInterface getLogin();

    public abstract DashboardInterface getDashboard();

    public abstract CategoriaInterface getCategoria();

    public abstract LibroInterface getLibro();

    public abstract LectorInterface getLector();

    public abstract PrestamoInterface getPrestamo();

    public abstract ConsultaInterface getConsulta();

    public abstract ReporteInterface getReporte();

    public static DAOFactory getDaoFactory(int tipo) {
        if (tipo == MYSQL) {
            return new MySQLDAOFactory();
        }
        throw new IllegalArgumentException("Motor de base de datos no soportado: " + tipo);
    }
}
