package br.edu.ifpr.palmas.hotel.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

import br.edu.ifpr.palmas.hotel.domain.suite.SituacaoSuite;
import br.edu.ifpr.palmas.hotel.domain.suite.Suite;
import br.edu.ifpr.palmas.hotel.domain.suite.SuiteDao;

/**
 * <h2>{@link SuiteController}</h2>
 *
 * Casos de uso de {@link Suite}: valida os dados e orquestra as operações de {@link SuiteDao}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class SuiteController
{
  private final SuiteDao suiteDao;

  public SuiteController(final SuiteDao suiteDao)
  {
    this.suiteDao = suiteDao;
  }

  public Suite insert(final Suite suite) throws SQLException
  {
    validate(suite);

    try
    {
      return suiteDao.insert(suite);
    }
    catch (final SQLIntegrityConstraintViolationException e)
    {
      throw new IllegalArgumentException("Já existe uma suíte cadastrada com este número.", e);
    }
  }

  public void update(final Suite suite) throws SQLException
  {
    requireId(suite.id());
    validate(suite);

    final var atual = suiteDao.findById(suite.id());

    if (atual.isPresent()
        && atual.get().situacao() == SituacaoSuite.OCUPADA
        && suite.situacao() != SituacaoSuite.OCUPADA)
    {
      throw new IllegalArgumentException(
          "Não é possível alterar a situação: a suíte possui estadia ativa.");
    }

    try
    {
      suiteDao.update(suite);
    }
    catch (final SQLIntegrityConstraintViolationException e)
    {
      throw new IllegalArgumentException("Já existe uma suíte cadastrada com este número.", e);
    }
  }

  public void deleteById(final long id) throws SQLException
  {
    suiteDao.deleteWithEstadias(id);
  }

  public Optional<Suite> findById(final long id) throws SQLException
  {
    return suiteDao.findById(id);
  }

  public List<Suite> findAll() throws SQLException
  {
    return suiteDao.findAll();
  }

  private static void validate(final Suite suite)
  {
    if (suite == null)
    {
      throw new IllegalArgumentException("A suíte é obrigatória.");
    }
    if (suite.numero() <= 0)
    {
      throw new IllegalArgumentException("O número da suíte deve ser positivo.");
    }
    if (suite.categoria() == null)
    {
      throw new IllegalArgumentException("A categoria da suíte é obrigatória.");
    }

    requireNonNegative(suite.valorDiaria(), "O valor da diária");

    if (suite.situacao() == null)
    {
      throw new IllegalArgumentException("A situação da suíte é obrigatória.");
    }
  }

  private static void requireId(final Long id)
  {
    if (id == null || id <= 0)
    {
      throw new IllegalArgumentException("O id da suíte é obrigatório para atualização.");
    }
  }

  private static void requireNonNegative(final BigDecimal value, final String field)
  {
    if (value == null || value.signum() < 0)
    {
      throw new IllegalArgumentException(field + " deve ser maior ou igual a zero.");
    }
  }
}
