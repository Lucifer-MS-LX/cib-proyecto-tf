package dao;

import interfaces.CategoriaInterface;
import interfaces.ConsultaInterface;
import interfaces.DashboardInterface;
import interfaces.LectorInterface;
import interfaces.LibroInterface;
import interfaces.LoginInterface;
import interfaces.PrestamoInterface;
import interfaces.ReporteInterface;
import modelos.CategoriaModel;
import modelos.ConsultaModel;
import modelos.DashboardModel;
import modelos.LectorModel;
import modelos.LibroModel;
import modelos.LoginModel;
import modelos.PrestamoModel;
import modelos.ReporteModel;

/**
 * Implementacion concreta de DAOFactory para MySQL 8 sobre JDBC puro.
 */
public class MySQLDAOFactory extends DAOFactory {

    @Override
    public String getMotorNombre() {
        return "MySQL 8 (JDBC)";
    }

    @Override
    public LoginInterface getLogin() {
        return new LoginModel();
    }

    @Override
    public DashboardInterface getDashboard() {
        return new DashboardModel();
    }

    @Override
    public CategoriaInterface getCategoria() {
        return new CategoriaModel();
    }

    @Override
    public LibroInterface getLibro() {
        return new LibroModel();
    }

    @Override
    public LectorInterface getLector() {
        return new LectorModel();
    }

    @Override
    public PrestamoInterface getPrestamo() {
        return new PrestamoModel();
    }

    @Override
    public ConsultaInterface getConsulta() {
        return new ConsultaModel();
    }

    @Override
    public ReporteInterface getReporte() {
        return new ReporteModel();
    }
}
