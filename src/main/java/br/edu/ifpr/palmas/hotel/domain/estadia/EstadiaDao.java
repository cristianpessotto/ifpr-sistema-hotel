package br.edu.ifpr.palmas.hotel.domain.estadia;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * <h2>{@link EstadiaDao}</h2>
 *
 * Contrato de acesso a dados de {@link Estadia}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public interface EstadiaDao
{
  Estadia insert(final Estadia estadia) throws SQLException;

  void update(final Estadia estadia) throws SQLException;

  void deleteById(final long id) throws SQLException;

  Optional<Estadia> findById(final long id) throws SQLException;

  void cancelCurrentAndFutureByCliente(final long clienteId) throws SQLException;

  boolean existsOverlap(
      long suiteId,
      LocalDate entrada,
      LocalDate saida,
      long ignoreId) throws SQLException;

  List<Estadia> findAll() throws SQLException;
}
