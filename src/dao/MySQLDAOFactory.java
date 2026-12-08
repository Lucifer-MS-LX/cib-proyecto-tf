package dao;

import interfaces.CategoriaInterface;
import interfaces.DashboardInterface;
import interfaces.LectorInterface;
import interfaces.LibroInterface;
import interfaces.LoginInterface;
import modelos.CategoriaModel;
import modelos.DashboardModel;
import modelos.LectorModel;
import modelos.LibroModel;
import modelos.LoginModel;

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
}
