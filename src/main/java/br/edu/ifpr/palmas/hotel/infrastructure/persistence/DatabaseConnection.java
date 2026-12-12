package br.edu.ifpr.palmas.hotel.infrastructure.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties;
import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties.Property;

/**
 * <h2>{@link DatabaseConnection}</h2>
 *
 * Cria conexões com o banco MySQL usando as credenciais de {@code application.properties}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 *
 * @see DatabaseConnectionException - exceção para erros de conexão com o banco de dados.
 */
public final class DatabaseConnection
{
  public static Connection open() throws SQLException
  {
    try
    {
      return DriverManager.getConnection(
          ConfigProperties.get(Property.DATABASE_URL),
          ConfigProperties.get(Property.DATABASE_USERNAME),
          ConfigProperties.get(Property.DATABASE_PASSWORD));
    }
    catch (final SQLException e)
    {
      throw new DatabaseConnectionException(e, e.getSQLState(), e.getErrorCode(), e);
    }
  }
}
