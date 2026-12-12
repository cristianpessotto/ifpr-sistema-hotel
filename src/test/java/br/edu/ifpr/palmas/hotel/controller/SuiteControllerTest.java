package br.edu.ifpr.palmas.hotel.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.ifpr.palmas.hotel.domain.suite.CategoriaSuite;
import br.edu.ifpr.palmas.hotel.domain.suite.SituacaoSuite;
import br.edu.ifpr.palmas.hotel.domain.suite.Suite;
import br.edu.ifpr.palmas.hotel.domain.suite.SuiteDao;

class SuiteControllerTest
{
  private final FakeSuiteDao suiteDao = new FakeSuiteDao();
  private final SuiteController controller = new SuiteController(suiteDao);

  @DisplayName("insert persiste uma suíte válida")
  @Test
  void insertPersistsValidSuite() throws SQLException
  {
    final var inserted = controller.insert(newSuite(101));

    assertEquals(1L, inserted.id());
    assertEquals(1, suiteDao.suites.size());
  }

  @DisplayName("insert rejeita número não positivo e diária negativa")
  @Test
  void insertRejectsInvalidNumberAndValue()
  {
    assertThrows(IllegalArgumentException.class, () -> controller.insert(newSuite(0)));
    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(new Suite(null, 101, CategoriaSuite.STANDARD,
            new BigDecimal("-1.00"), SituacaoSuite.DISPONIVEL)));
  }

  @DisplayName("insert traduz número duplicado em mensagem de negócio")
  @Test
  void insertTranslatesDuplicateNumber()
  {
    suiteDao.duplicateNumber = true;

    final var exception = assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newSuite(101)));

    assertEquals("Já existe uma suíte cadastrada com este número.", exception.getMessage());
  }

  @DisplayName("update traduz número duplicado em mensagem de negócio")
  @Test
  void updateTranslatesDuplicateNumber()
  {
    suiteDao.duplicateNumber = true;

    final var exception = assertThrows(IllegalArgumentException.class,
        () -> controller.update(new Suite(1L, 101, CategoriaSuite.STANDARD,
            new BigDecimal("150.00"), SituacaoSuite.DISPONIVEL)));

    assertEquals("Já existe uma suíte cadastrada com este número.", exception.getMessage());
  }

  @DisplayName("deleteById exclui a suíte e as estadias vinculadas")
  @Test
  void deleteByIdRemovesSuiteAndStays() throws SQLException
  {
    controller.deleteById(1);

    assertEquals(1, suiteDao.deletedWithEstadias);
  }

  private static Suite newSuite(final int numero)
  {
    return new Suite(null, numero, CategoriaSuite.STANDARD, new BigDecimal("150.00"),
        SituacaoSuite.DISPONIVEL);
  }

  private static final class FakeSuiteDao implements SuiteDao
  {
    private final List<Suite> suites = new ArrayList<>();
    private boolean duplicateNumber;
    private int deletedWithEstadias;

    @Override
    public Suite insert(final Suite suite) throws SQLException
    {
      if (duplicateNumber)
      {
        throw new SQLIntegrityConstraintViolationException("Duplicate entry");
      }

      final var inserted = new Suite((long) suites.size() + 1, suite.numero(),
          suite.categoria(), suite.valorDiaria(), suite.situacao());

      suites.add(inserted);

      return inserted;
    }

    @Override
    public void update(final Suite suite) throws SQLException
    {
      if (duplicateNumber)
      {
        throw new SQLIntegrityConstraintViolationException("Duplicate entry");
      }
    }

    @Override
    public void deleteById(final long id) throws SQLException
    {}

    @Override
    public void deleteWithEstadias(final long suiteId) throws SQLException
    {
      deletedWithEstadias++;
    }

    @Override
    public Optional<Suite> findById(final long id) throws SQLException
    {
      return Optional.empty();
    }

    @Override
    public List<Suite> findAll() throws SQLException
    {
      return suites;
    }
  }
}
