package br.edu.ifpr.palmas.hotel.domain.suite;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * <h2>{@link SuiteDao}</h2>
 *
 * Contrato de acesso a dados de {@link Suite}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public interface SuiteDao
{
  Suite insert(final Suite suite) throws SQLException;

  void update(final Suite suite) throws SQLException;

  void deleteById(final long id) throws SQLException;

  void deleteWithEstadias(final long suiteId) throws SQLException;

  Optional<Suite> findById(final long id) throws SQLException;

  List<Suite> findAll() throws SQLException;
}
