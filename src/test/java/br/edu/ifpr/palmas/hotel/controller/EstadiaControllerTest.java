package br.edu.ifpr.palmas.hotel.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.ifpr.palmas.hotel.domain.estadia.Estadia;
import br.edu.ifpr.palmas.hotel.domain.estadia.EstadiaDao;
import br.edu.ifpr.palmas.hotel.domain.suite.CategoriaSuite;
import br.edu.ifpr.palmas.hotel.domain.suite.SituacaoSuite;
import br.edu.ifpr.palmas.hotel.domain.suite.Suite;
import br.edu.ifpr.palmas.hotel.domain.suite.SuiteDao;

class EstadiaControllerTest
{
  private final FakeEstadiaDao estadiaDao = new FakeEstadiaDao();
  private final FakeSuiteDao suiteDao = new FakeSuiteDao();
  private final EstadiaController controller = new EstadiaController(estadiaDao, suiteDao);

  @DisplayName("insert calcula o total pela diária e pelos dias")
  @Test
  void insertCalculatesTotal() throws SQLException
  {
    final var entrada = LocalDate.now();
    final var inserted = controller.insert(newEstadia(entrada, entrada.plusDays(3)));

    assertEquals(new BigDecimal("450.00"), inserted.valorTotal());
  }

  @DisplayName("insert rejeita entrada no passado")
  @Test
  void insertRejectsPastEntry()
  {
    final var entrada = LocalDate.now().minusDays(1);

    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newEstadia(entrada, entrada.plusDays(1))));
  }

  @DisplayName("insert rejeita saída não posterior à entrada")
  @Test
  void insertRejectsInvalidPeriod()
  {
    final var entrada = LocalDate.now();

    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newEstadia(entrada, entrada)));
  }

  @DisplayName("insert rejeita sobreposição de período na mesma suíte")
  @Test
  void insertRejectsOverlap()
  {
    estadiaDao.overlap = true;

    final var entrada = LocalDate.now();

    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newEstadia(entrada, entrada.plusDays(1))));
  }

  private static Estadia newEstadia(final LocalDate entrada, final LocalDate saida)
  {
    return new Estadia(null, 1, 1, 2, entrada, saida, BigDecimal.ZERO, false);
  }

  private static final class FakeSuiteDao implements SuiteDao
  {
    @Override
    public Suite insert(final Suite suite) throws SQLException
    {
      return suite;
    }

    @Override
    public void update(final Suite suite) throws SQLException
    {}

    @Override
    public void deleteById(final long id) throws SQLException
    {}

    @Override
    public void deleteWithEstadias(final long suiteId) throws SQLException
    {}

    @Override
    public Optional<Suite> findById(final long id) throws SQLException
    {
      return Optional.of(new Suite(id, 101, CategoriaSuite.STANDARD,
          new BigDecimal("150.00"), SituacaoSuite.DISPONIVEL));
    }

    @Override
    public List<Suite> findAll() throws SQLException
    {
      return List.of();
    }
  }

  private static final class FakeEstadiaDao implements EstadiaDao
  {
    private boolean overlap;

    @Override
    public Estadia insert(final Estadia estadia) throws SQLException
    {
      return new Estadia(1L, estadia.suiteId(), estadia.clienteId(), estadia.atendenteId(),
          estadia.entrada(), estadia.saida(), estadia.valorTotal(), estadia.cancelada());
    }

    @Override
    public void update(final Estadia estadia) throws SQLException
    {}

    @Override
    public void deleteById(final long id) throws SQLException
    {}

    @Override
    public Optional<Estadia> findById(final long id) throws SQLException
    {
      return Optional.empty();
    }

    @Override
    public void cancelCurrentAndFutureByCliente(final long clienteId) throws SQLException
    {}

    @Override
    public boolean existsOverlap(
        final long suiteId,
        final LocalDate entrada,
        final LocalDate saida,
        final long ignoreId) throws SQLException
    {
      return overlap;
    }

    @Override
    public List<Estadia> findAll() throws SQLException
    {
      return List.of();
    }
  }
}
