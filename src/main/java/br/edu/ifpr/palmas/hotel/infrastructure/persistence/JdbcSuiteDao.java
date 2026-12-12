package br.edu.ifpr.palmas.hotel.infrastructure.persistence;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.ifpr.palmas.hotel.domain.suite.CategoriaSuite;
import br.edu.ifpr.palmas.hotel.domain.suite.SituacaoSuite;
import br.edu.ifpr.palmas.hotel.domain.suite.Suite;
import br.edu.ifpr.palmas.hotel.domain.suite.SuiteDao;

/**
 * <h2>{@link JdbcSuiteDao}</h2>
 *
 * Implementação JDBC de {@link SuiteDao} sobre a tabela {@code suites}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class JdbcSuiteDao implements SuiteDao
{
  private static final String COLUMNS =
      "s.id, s.numero, s.categoria, s.valor_diaria, "
          + "CASE WHEN EXISTS ("
          + "SELECT 1 FROM estadias e "
          + "WHERE e.suite_id = s.id AND e.cancelada = 0 "
          + "AND e.entrada <= CURDATE() AND e.saida >= CURDATE()) "
          + "THEN 'OCUPADA' ELSE s.situacao END AS situacao";

  @Override
  public Suite insert(final Suite suite) throws SQLException
  {
    final var sql = """
        INSERT INTO suites (numero, categoria, valor_diaria, situacao)
        VALUES (?, ?, ?, ?)
        """;

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
    {
      setFields(statement, suite);
      statement.executeUpdate();

      try (var keys = statement.getGeneratedKeys())
      {
        if (keys.next())
        {
          return withId(suite, keys.getLong(1));
        }
      }
    }

    throw new SQLException("Não foi possível obter o id gerado da suíte.");
  }

  @Override
  public void update(final Suite suite) throws SQLException
  {
    final var sql = """
        UPDATE suites
        SET numero = ?, categoria = ?, valor_diaria = ?,
            situacao = IF(? = 'OCUPADA', situacao, ?)
        WHERE id = ?
        """;

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql))
    {
      setFields(statement, suite);
      statement.setString(5, suite.situacao().name());
      statement.setLong(6, suite.id());
      statement.executeUpdate();
    }
  }

  @Override
  public void deleteById(final long id) throws SQLException
  {
    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement("DELETE FROM suites WHERE id = ?"))
    {
      statement.setLong(1, id);
      statement.executeUpdate();
    }
  }

  @Override
  public void deleteWithEstadias(final long suiteId) throws SQLException
  {
    try (var connection = DatabaseConnection.open())
    {
      connection.setAutoCommit(false);

      try (var deleteEstadias =
          connection.prepareStatement("DELETE FROM estadias WHERE suite_id = ?");
          var deleteSuite =
              connection.prepareStatement("DELETE FROM suites WHERE id = ?"))
      {
        deleteEstadias.setLong(1, suiteId);
        deleteEstadias.executeUpdate();

        deleteSuite.setLong(1, suiteId);
        deleteSuite.executeUpdate();

        connection.commit();
      }
      catch (final SQLException e)
      {
        connection.rollback();
        throw e;
      }
    }
  }

  @Override
  public Optional<Suite> findById(final long id) throws SQLException
  {
    final var sql = "SELECT " + COLUMNS + " FROM suites s WHERE s.id = ?";

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql))
    {
      statement.setLong(1, id);

      try (var resultSet = statement.executeQuery())
      {
        if (resultSet.next())
        {
          return Optional.of(map(resultSet));
        }
      }
    }

    return Optional.empty();
  }

  @Override
  public List<Suite> findAll() throws SQLException
  {
    final var sql = "SELECT " + COLUMNS + " FROM suites s ORDER BY s.id";
    final var suites = new ArrayList<Suite>();

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql);
        var resultSet = statement.executeQuery())
    {
      while (resultSet.next())
      {
        suites.add(map(resultSet));
      }
    }

    return suites;
  }

  private static void setFields(final PreparedStatement statement, final Suite suite)
      throws SQLException
  {
    statement.setInt(1, suite.numero());
    statement.setString(2, suite.categoria().name());
    statement.setBigDecimal(3, suite.valorDiaria());
    statement.setString(4, suite.situacao().name());
  }

  private static Suite withId(final Suite suite, final long id)
  {
    return new Suite(id, suite.numero(), suite.categoria(), suite.valorDiaria(),
        suite.situacao());
  }

  private static Suite map(final ResultSet resultSet) throws SQLException
  {
    return new Suite(
        resultSet.getLong("id"),
        resultSet.getInt("numero"),
        CategoriaSuite.valueOf(resultSet.getString("categoria")),
        resultSet.getBigDecimal("valor_diaria"),
        SituacaoSuite.valueOf(resultSet.getString("situacao")));
  }
}
