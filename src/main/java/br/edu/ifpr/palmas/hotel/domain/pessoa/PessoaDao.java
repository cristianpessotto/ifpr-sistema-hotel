package br.edu.ifpr.palmas.hotel.domain.pessoa;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * <h2>{@link PessoaDao}</h2>
 *
 * Contrato de acesso a dados de {@link Pessoa}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public interface PessoaDao
{
  Pessoa insert(final Pessoa pessoa) throws SQLException;

  void update(final Pessoa pessoa) throws SQLException;

  void setAtivo(final long id, final boolean ativo) throws SQLException;

  void deleteById(final long id) throws SQLException;

  Optional<Pessoa> findById(final long id) throws SQLException;

  List<Pessoa> findByTipo(final TipoPessoa tipo) throws SQLException;

  List<Pessoa> findAll() throws SQLException;
}
