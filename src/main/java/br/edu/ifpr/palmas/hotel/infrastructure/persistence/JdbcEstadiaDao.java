package br.edu.ifpr.palmas.hotel.infrastructure.persistence;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.ifpr.palmas.hotel.domain.estadia.Estadia;
import br.edu.ifpr.palmas.hotel.domain.estadia.EstadiaDao;

/**
 * <h2>{@link JdbcEstadiaDao}</h2>
 *
 * Implementação JDBC de {@link EstadiaDao} sobre a tabela {@code estadias}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class JdbcEstadiaDao implements EstadiaDao
{
  private static final String COLUMNS =
      "id, suite_id, cliente_id, atendente_id, entrada, saida, valor_total, cancelada";

  @Override
  public Estadia insert(final Estadia estadia) throws SQLException
  {
    final var sql = """
        INSERT INTO estadias (suite_id, cliente_id, atendente_id, entrada, saida,
            valor_total, cancelada)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
    {
      setFields(statement, estadia);
      statement.executeUpdate();

      try (var keys = statement.getGeneratedKeys())
      {
        if (keys.next())
        {
          return withId(estadia, keys.getLong(1));
        }
      }
    }

    throw new SQLException("Não foi possível obter o id gerado da estadia.");
  }

  @Override
  public void update(final Estadia estadia) throws SQLException
  {
    final var sql = """
        UPDATE estadias
        SET suite_id = ?, cliente_id = ?, atendente_id = ?, entrada = ?, saida = ?,
            valor_total = ?, cancelada = ?
        WHERE id = ?
        """;

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql))
    {
      setFields(statement, estadia);
      statement.setLong(8, estadia.id());
      statement.executeUpdate();
    }
  }

  @Override
  public void deleteById(final long id) throws SQLException
  {
    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement("DELETE FROM estadias WHERE id = ?"))
    {
      statement.setLong(1, id);
      statement.executeUpdate();
    }
  }

  @Override
  public Optional<Estadia> findById(final long id) throws SQLException
  {
    final var sql = "SELECT " + COLUMNS + " FROM estadias WHERE id = ?";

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
  public boolean existsOverlap(
      final long suiteId,
      final LocalDate entrada,
      final LocalDate saida,
      final long ignoreId) throws SQLException
  {
    final var sql = """
        SELECT COUNT(*)
        FROM estadias
        WHERE suite_id = ?
          AND cancelada = 0
          AND entrada <= ?
          AND saida >= ?
          AND id <> ?
        """;

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql))
    {
      statement.setLong(1, suiteId);
      statement.setObject(2, saida);
      statement.setObject(3, entrada);
      statement.setLong(4, ignoreId);

      try (var resultSet = statement.executeQuery())
      {
        resultSet.next();

        return resultSet.getInt(1) > 0;
      }
    }
  }

  @Override
  public void cancelCurrentAndFutureByCliente(final long clienteId) throws SQLException
  {
    final var sql = """
        UPDATE estadias
        SET cancelada = 1
        WHERE cliente_id = ?
          AND saida >= CURDATE()
          AND cancelada = 0
        """;

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql))
    {
      statement.setLong(1, clienteId);
      statement.executeUpdate();
    }
  }

  @Override
  public List<Estadia> findAll() throws SQLException
  {
    final var sql = "SELECT " + COLUMNS + " FROM estadias ORDER BY id";
    final var estadias = new ArrayList<Estadia>();

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql);
        var resultSet = statement.executeQuery())
    {
      while (resultSet.next())
      {
        estadias.add(map(resultSet));
      }
    }

    return estadias;
  }

  private static void setFields(final PreparedStatement statement, final Estadia estadia)
      throws SQLException
  {
    statement.setLong(1, estadia.suiteId());
    statement.setLong(2, estadia.clienteId());
    statement.setLong(3, estadia.atendenteId());
    statement.setObject(4, estadia.entrada());
    statement.setObject(5, estadia.saida());
    statement.setBigDecimal(6, estadia.valorTotal());
    statement.setBoolean(7, estadia.cancelada());
  }

  private static Estadia withId(final Estadia estadia, final long id)
  {
    return new Estadia(id, estadia.suiteId(), estadia.clienteId(), estadia.atendenteId(),
        estadia.entrada(), estadia.saida(), estadia.valorTotal(), estadia.cancelada());
  }

  private static Estadia map(final ResultSet resultSet) throws SQLException
  {
    return new Estadia(
        resultSet.getLong("id"),
        resultSet.getLong("suite_id"),
        resultSet.getLong("cliente_id"),
        resultSet.getLong("atendente_id"),
        resultSet.getDate("entrada").toLocalDate(),
        resultSet.getDate("saida").toLocalDate(),
        resultSet.getBigDecimal("valor_total"),
        resultSet.getBoolean("cancelada"));
  }
}
