package br.edu.ifpr.palmas.hotel.infrastructure.persistence;

import java.sql.SQLException;

/**
 * <h2>{@link DatabaseConnectionException}</h2>
 *
 * Exceção que representa erros de conexão com o banco de dados MySQL.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class DatabaseConnectionException extends SQLException
{
  private static final String MYSQL_STATE_INVALID_CREDENTIALS = "28000";
  private static final String MYSQL_STATE_DATABASE_UNAVAILABLE = "42000";
  private static final String MYSQL_STATE_CONNECTION_FAILURE_PREFIX = "08";

  public DatabaseConnectionException(
      final SQLException e,
      final String sqlState,
      final int vendorCode,
      final Throwable cause)
  {
    super(describeConnectionError(e), sqlState, vendorCode, cause);
  }

  private static String describeConnectionError(final SQLException exception)
  {
    final var sqlState = exception.getSQLState();
    final var errorCode = exception.getErrorCode();

    var title = "<h2>Erro de conexão</h2>";
    var body = "<p>Não foi possível conectar com o banco de dados.</p>";

    if (sqlState != null && sqlState.startsWith(MYSQL_STATE_CONNECTION_FAILURE_PREFIX))
    {
      title = "<h2>Serviço MySQL indisponível</h2>";
      body = "<p>Não foi possível conectar ao servidor MySQL.</p>"
          + "<ul>"
          + "<li>Verifique se o serviço do MySQL está em execução.</li>"
          + "<li>Confira host e porta em <b>database.url</b>.</li>"
          + "</ul>";
    }
    else if (MYSQL_STATE_DATABASE_UNAVAILABLE.equals(sqlState))
    {
      title = "<h2>Banco de dados não encontrado</h2>";
      body = "<p>O banco em <b>database.url</b> não existe ou o usuário não tem acesso.</p>"
          + "<p>Execute o script <b>create.sql</b> para criar o banco e conceder as permissões.</p>";
    }
    else if (MYSQL_STATE_INVALID_CREDENTIALS.equals(sqlState))
    {
      title = "<h2>Usuário ou senha inválidos</h2>";
      body = "<p>O MySQL recusou a autenticação do usuário configurado.</p>"
          + "<ul>"
          + "<li>Confira <b>database.username</b> e <b>database.password</b>.</li>"
          + "<li>Verifique se o usuário pode conectar a partir deste host.</li>"
          + "</ul>";
    }

    return "<html>%s <br> %s <br> %s</html>".formatted(
        title,
        body,
        "<p>SQLState: <b>%s</b> <br> Código MySQL: <b>%d</b></p>".formatted(
            sqlState == null || sqlState.isEmpty() ? "desconhecido" : sqlState,
            errorCode));
  }
}
