package br.edu.ifpr.palmas.hotel.controller;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.edu.ifpr.palmas.hotel.domain.estadia.EstadiaDao;
import br.edu.ifpr.palmas.hotel.domain.pessoa.Pessoa;
import br.edu.ifpr.palmas.hotel.domain.pessoa.PessoaDao;
import br.edu.ifpr.palmas.hotel.domain.pessoa.TipoPessoa;

/**
 * <h2>{@link PessoaController}</h2>
 *
 * Casos de uso de {@link Pessoa}: valida os dados e orquestra as operações de {@link PessoaDao}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class PessoaController
{
  private static final int NOME_MAX_LENGTH = 100;
  private static final int TELEFONE_MAX_LENGTH = 20;
  private static final int PLACA_MAX_LENGTH = 8;
  private static final int MATRICULA_MAX_LENGTH = 10;

  private final PessoaDao pessoaDao;
  private final EstadiaDao estadiaDao;

  public PessoaController(final PessoaDao pessoaDao, final EstadiaDao estadiaDao)
  {
    this.pessoaDao = pessoaDao;
    this.estadiaDao = estadiaDao;
  }

  public Pessoa insert(final Pessoa pessoa) throws SQLException
  {
    validate(pessoa);

    try
    {
      return pessoaDao.insert(pessoa);
    }
    catch (final SQLIntegrityConstraintViolationException e)
    {
      throw new IllegalArgumentException("Já existe uma pessoa cadastrada com este CPF.", e);
    }
  }

  public void update(final Pessoa pessoa) throws SQLException
  {
    requireId(pessoa.id());
    validate(pessoa);

    try
    {
      pessoaDao.update(pessoa);
    }
    catch (final SQLIntegrityConstraintViolationException e)
    {
      throw new IllegalArgumentException("Já existe uma pessoa cadastrada com este CPF.", e);
    }
  }

  public void deleteById(final long id) throws SQLException
  {
    pessoaDao.deleteById(id);
  }

  public void deactivate(final long id) throws SQLException
  {
    final var pessoa = pessoaDao.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Pessoa não encontrada."));

    if (pessoa.tipo() == TipoPessoa.CLIENTE)
    {
      estadiaDao.cancelCurrentAndFutureByCliente(id);
    }

    pessoaDao.setAtivo(id, false);
  }

  public void activate(final long id) throws SQLException
  {
    pessoaDao.setAtivo(id, true);
  }

  public Optional<Pessoa> findById(final long id) throws SQLException
  {
    return pessoaDao.findById(id);
  }

  public List<Pessoa> findByTipo(final TipoPessoa tipo) throws SQLException
  {
    if (tipo == null)
    {
      throw new IllegalArgumentException("O tipo da pessoa é obrigatório.");
    }

    final var ativos = new ArrayList<Pessoa>();

    for (final var pessoa : pessoaDao.findByTipo(tipo))
    {
      if (pessoa.ativo())
      {
        ativos.add(pessoa);
      }
    }

    return ativos;
  }

  public List<Pessoa> findAll() throws SQLException
  {
    return pessoaDao.findAll();
  }

  private static void validate(final Pessoa pessoa)
  {
    if (pessoa == null)
    {
      throw new IllegalArgumentException("A pessoa é obrigatória.");
    }
    if (pessoa.tipo() == null)
    {
      throw new IllegalArgumentException("O tipo da pessoa é obrigatório.");
    }
    if (pessoa.nome() == null || pessoa.nome().isBlank())
    {
      throw new IllegalArgumentException("O nome da pessoa é obrigatório.");
    }
    if (pessoa.nome().length() > NOME_MAX_LENGTH)
    {
      throw new IllegalArgumentException(
          "O nome da pessoa deve ter no máximo " + NOME_MAX_LENGTH + " caracteres.");
    }
    if (pessoa.cpf() == null || !pessoa.cpf().matches("\\d{11}"))
    {
      throw new IllegalArgumentException("O CPF deve conter exatamente 11 dígitos.");
    }

    requireMaxLength(pessoa.telefone(), TELEFONE_MAX_LENGTH, "O telefone");
    requireMaxLength(pessoa.placaVeiculo(), PLACA_MAX_LENGTH, "A placa do veículo");
    requireMaxLength(pessoa.matricula(), MATRICULA_MAX_LENGTH, "A matrícula");
  }

  private static void requireMaxLength(
      final String value,
      final int maxLength,
      final String field)
  {
    if (value != null && value.length() > maxLength)
    {
      throw new IllegalArgumentException(
          field + " deve ter no máximo " + maxLength + " caracteres.");
    }
  }

  private static void requireId(final Long id)
  {
    if (id == null || id <= 0)
    {
      throw new IllegalArgumentException("O id da pessoa é obrigatório para atualização.");
    }
  }
}
