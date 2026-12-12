package br.edu.ifpr.palmas.hotel.infrastructure.persistence;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.ifpr.palmas.hotel.domain.pessoa.Pessoa;
import br.edu.ifpr.palmas.hotel.domain.pessoa.PessoaDao;
import br.edu.ifpr.palmas.hotel.domain.pessoa.TipoPessoa;
import br.edu.ifpr.palmas.hotel.domain.pessoa.Turno;

/**
 * <h2>{@link JdbcPessoaDao}</h2>
 *
 * Implementação JDBC de {@link PessoaDao} sobre a tabela {@code pessoas}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class JdbcPessoaDao implements PessoaDao
{
  private static final String COLUMNS =
      "id, tipo, nome, cpf, telefone, placa_veiculo, matricula, turno, ativo";

  @Override
  public Pessoa insert(final Pessoa pessoa) throws SQLException
  {
    final var sql = """
        INSERT INTO pessoas (tipo, nome, cpf, telefone, placa_veiculo,
            matricula, turno, ativo)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
    {
      setFields(statement, pessoa);
      statement.executeUpdate();

      try (var keys = statement.getGeneratedKeys())
      {
        if (keys.next())
        {
          return withId(pessoa, keys.getLong(1));
        }
      }
    }

    throw new SQLException("Não foi possível obter o id gerado da pessoa.");
  }

  @Override
  public void update(final Pessoa pessoa) throws SQLException
  {
    final var sql = """
        UPDATE pessoas
        SET tipo = ?, nome = ?, cpf = ?, telefone = ?,
            placa_veiculo = ?, matricula = ?, turno = ?, ativo = ?
        WHERE id = ?
        """;

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql))
    {
      setFields(statement, pessoa);
      statement.setLong(9, pessoa.id());
      statement.executeUpdate();
    }
  }

  @Override
  public void deleteById(final long id) throws SQLException
  {
    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement("DELETE FROM pessoas WHERE id = ?"))
    {
      statement.setLong(1, id);
      statement.executeUpdate();
    }
  }

  @Override
  public void setAtivo(final long id, final boolean ativo) throws SQLException
  {
    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement("UPDATE pessoas SET ativo = ? WHERE id = ?"))
    {
      statement.setBoolean(1, ativo);
      statement.setLong(2, id);
      statement.executeUpdate();
    }
  }

  @Override
  public Optional<Pessoa> findById(final long id) throws SQLException
  {
    final var sql = "SELECT " + COLUMNS + " FROM pessoas WHERE id = ?";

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
  public List<Pessoa> findByTipo(final TipoPessoa tipo) throws SQLException
  {
    final var sql = "SELECT " + COLUMNS + " FROM pessoas WHERE tipo = ? ORDER BY id";
    final var pessoas = new ArrayList<Pessoa>();

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql))
    {
      statement.setString(1, tipo.name());

      try (var resultSet = statement.executeQuery())
      {
        while (resultSet.next())
        {
          pessoas.add(map(resultSet));
        }
      }
    }

    return pessoas;
  }

  @Override
  public List<Pessoa> findAll() throws SQLException
  {
    final var sql = "SELECT " + COLUMNS + " FROM pessoas ORDER BY id";
    final var pessoas = new ArrayList<Pessoa>();

    try (var connection = DatabaseConnection.open();
        var statement = connection.prepareStatement(sql);
        var resultSet = statement.executeQuery())
    {
      while (resultSet.next())
      {
        pessoas.add(map(resultSet));
      }
    }

    return pessoas;
  }

  private static void setFields(final PreparedStatement statement, final Pessoa pessoa)
      throws SQLException
  {
    statement.setString(1, pessoa.tipo().name());
    statement.setString(2, pessoa.nome());
    statement.setString(3, pessoa.cpf());
    statement.setString(4, pessoa.telefone());
    statement.setString(5, pessoa.placaVeiculo());
    statement.setString(6, pessoa.matricula());
    statement.setString(7, pessoa.turno() == null ? null : pessoa.turno().name());
    statement.setBoolean(8, pessoa.ativo());
  }

  private static Pessoa withId(final Pessoa pessoa, final long id)
  {
    return new Pessoa(id, pessoa.tipo(), pessoa.nome(), pessoa.cpf(), pessoa.telefone(),
        pessoa.placaVeiculo(), pessoa.matricula(), pessoa.turno(), pessoa.ativo());
  }

  private static Pessoa map(final ResultSet resultSet) throws SQLException
  {
    final var turno = resultSet.getString("turno");

    return new Pessoa(
        resultSet.getLong("id"),
        TipoPessoa.valueOf(resultSet.getString("tipo")),
        resultSet.getString("nome"),
        resultSet.getString("cpf"),
        resultSet.getString("telefone"),
        resultSet.getString("placa_veiculo"),
        resultSet.getString("matricula"),
        turno == null ? null : Turno.valueOf(turno),
        resultSet.getBoolean("ativo"));
  }
}
