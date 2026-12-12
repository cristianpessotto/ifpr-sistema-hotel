package br.edu.ifpr.palmas.hotel.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import br.edu.ifpr.palmas.hotel.domain.estadia.Estadia;
import br.edu.ifpr.palmas.hotel.domain.estadia.EstadiaDao;
import br.edu.ifpr.palmas.hotel.domain.suite.SuiteDao;

/**
 * <h2>{@link EstadiaController}</h2>
 *
 * Casos de uso de {@link Estadia}: valida os dados, impede sobreposição de períodos na mesma suíte
 * e calcula o valor total pela diária da suíte.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class EstadiaController
{
  private final EstadiaDao estadiaDao;
  private final SuiteDao suiteDao;

  public EstadiaController(final EstadiaDao estadiaDao, final SuiteDao suiteDao)
  {
    this.estadiaDao = estadiaDao;
    this.suiteDao = suiteDao;
  }

  public Estadia insert(final Estadia estadia) throws SQLException
  {
    validate(estadia);

    if (estadia.entrada().isBefore(LocalDate.now()))
    {
      throw new IllegalArgumentException("A entrada não pode ser anterior a hoje.");
    }

    return estadiaDao.insert(price(estadia, 0));
  }

  public void update(final Estadia estadia) throws SQLException
  {
    requireId(estadia.id());
    validate(estadia);
    estadiaDao.update(price(estadia, estadia.id()));
  }

  public void deleteById(final long id) throws SQLException
  {
    estadiaDao.deleteById(id);
  }

  public Optional<Estadia> findById(final long id) throws SQLException
  {
    return estadiaDao.findById(id);
  }

  public List<Estadia> findAll() throws SQLException
  {
    return estadiaDao.findAll();
  }

  private Estadia price(final Estadia estadia, final long ignoreId) throws SQLException
  {
    if (!estadia.cancelada()
        && estadiaDao.existsOverlap(
            estadia.suiteId(),
            estadia.entrada(),
            estadia.saida(),
            ignoreId))
    {
      throw new IllegalArgumentException("A suíte já possui uma estadia no período informado.");
    }

    final var suite = suiteDao.findById(estadia.suiteId())
        .orElseThrow(() -> new IllegalArgumentException("Suíte não encontrada."));
    final var valorTotal = suite.valorDiaria().multiply(BigDecimal.valueOf(estadia.dias()));

    return new Estadia(
        estadia.id(),
        estadia.suiteId(),
        estadia.clienteId(),
        estadia.atendenteId(),
        estadia.entrada(),
        estadia.saida(),
        valorTotal,
        estadia.cancelada());
  }

  private static void validate(final Estadia estadia)
  {
    if (estadia == null)
    {
      throw new IllegalArgumentException("A estadia é obrigatória.");
    }
    if (estadia.suiteId() <= 0 || estadia.clienteId() <= 0 || estadia.atendenteId() <= 0)
    {
      throw new IllegalArgumentException("Os ids de suíte, cliente e atendente são obrigatórios.");
    }
    if (estadia.entrada() == null)
    {
      throw new IllegalArgumentException("A entrada da estadia é obrigatória.");
    }
    if (estadia.saida() == null)
    {
      throw new IllegalArgumentException("A saída da estadia é obrigatória.");
    }
    if (!estadia.saida().isAfter(estadia.entrada()))
    {
      throw new IllegalArgumentException("A saída deve ser pelo menos um dia após a entrada.");
    }
  }

  private static void requireId(final Long id)
  {
    if (id == null || id <= 0)
    {
      throw new IllegalArgumentException("O id da estadia é obrigatório para atualização.");
    }
  }
}
