package br.edu.ifpr.palmas.hotel.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.edu.ifpr.palmas.hotel.domain.estadia.Estadia;
import br.edu.ifpr.palmas.hotel.domain.estadia.EstadiaDao;
import br.edu.ifpr.palmas.hotel.domain.pessoa.Pessoa;
import br.edu.ifpr.palmas.hotel.domain.pessoa.PessoaDao;
import br.edu.ifpr.palmas.hotel.domain.pessoa.TipoPessoa;
import br.edu.ifpr.palmas.hotel.domain.pessoa.Turno;

class PessoaControllerTest
{
  private final FakePessoaDao pessoaDao = new FakePessoaDao();
  private final FakeEstadiaDao estadiaDao = new FakeEstadiaDao();
  private final PessoaController controller = new PessoaController(pessoaDao, estadiaDao);

  @DisplayName("insert persiste uma pessoa válida")
  @Test
  void insertPersistsValidPessoa() throws SQLException
  {
    final var inserted = controller.insert(newPessoa("Joao Pereira", "33344455566"));

    assertEquals(1L, inserted.id());
    assertEquals(1, pessoaDao.pessoas.size());
  }

  @DisplayName("insert rejeita campos obrigatórios vazios")
  @Test
  void insertRejectsEmptyRequiredFields()
  {
    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newPessoa(" ", "33344455566")));
    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newPessoa("Joao Pereira", "")));
  }

  @DisplayName("insert rejeita valores acima do limite das colunas")
  @Test
  void insertRejectsValuesAboveColumnLimit()
  {
    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newPessoa("a".repeat(101), "33344455566")));
    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newPessoa("Joao Pereira", "33344455566", "1".repeat(21))));
    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(new Pessoa(null, TipoPessoa.CLIENTE, "Joao Pereira",
            "33344455566", null, "1".repeat(9), null, null, true)));
    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(new Pessoa(null, TipoPessoa.CLIENTE, "Joao Pereira",
            "33344455566", null, null, "1".repeat(11), null, true)));
  }

  @DisplayName("insert traduz CPF duplicado em mensagem de negócio")
  @Test
  void insertTranslatesDuplicateCpf()
  {
    pessoaDao.duplicateCpf = true;

    final var exception = assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newPessoa("Joao Pereira", "33344455566")));

    assertEquals("Já existe uma pessoa cadastrada com este CPF.", exception.getMessage());
  }

  @DisplayName("update traduz CPF duplicado em mensagem de negócio")
  @Test
  void updateTranslatesDuplicateCpf()
  {
    pessoaDao.duplicateCpf = true;

    final var exception = assertThrows(IllegalArgumentException.class,
        () -> controller.update(new Pessoa(1L, TipoPessoa.CLIENTE, "Joao Pereira",
            "33344455566", "46999020003", null, null, null, true)));

    assertEquals("Já existe uma pessoa cadastrada com este CPF.", exception.getMessage());
  }

  @DisplayName("insert rejeita tipo nulo e CPF com formato inválido")
  @Test
  void insertRejectsInvalidTypeAndCpf()
  {
    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(new Pessoa(null, null, "Joao Pereira", "33344455566",
            null, null, null, null, true)));
    assertThrows(IllegalArgumentException.class,
        () -> controller.insert(newPessoa("Joao Pereira", "123")));
  }

  @DisplayName("deactivate desativa o cliente e cancela as estadias atuais e futuras")
  @Test
  void deactivateCancelsCurrentAndFutureStays() throws SQLException
  {
    controller.deactivate(1);

    assertFalse(pessoaDao.pessoa.ativo());
    assertEquals(1L, estadiaDao.clienteCancelado);
  }

  @DisplayName("deactivate de atendente não mexe nas estadias")
  @Test
  void deactivateAttendantDoesNotCancelStays() throws SQLException
  {
    pessoaDao.pessoa = new Pessoa(1L, TipoPessoa.ATENDENTE, "Carla Menezes",
        "11122233344", null, null, "A001", Turno.NOITE, true);

    controller.deactivate(1);

    assertEquals(0L, estadiaDao.clienteCancelado);
  }

  private static Pessoa newPessoa(final String nome, final String cpf)
  {
    return newPessoa(nome, cpf, "46999020003");
  }

  private static Pessoa newPessoa(final String nome, final String cpf, final String telefone)
  {
    return new Pessoa(null, TipoPessoa.CLIENTE, nome, cpf, telefone,
        "ABC1D23", null, null, true);
  }

  private static final class FakePessoaDao implements PessoaDao
  {
    private final List<Pessoa> pessoas = new ArrayList<>();
    private boolean duplicateCpf;
    private Pessoa pessoa = new Pessoa(1L, TipoPessoa.CLIENTE, "Joao Pereira",
        "33344455566", null, null, null, null, true);

    @Override
    public Pessoa insert(final Pessoa pessoa) throws SQLException
    {
      if (duplicateCpf)
      {
        throw new SQLIntegrityConstraintViolationException("Duplicate entry");
      }

      final var inserted = new Pessoa((long) pessoas.size() + 1, pessoa.tipo(),
          pessoa.nome(), pessoa.cpf(), pessoa.telefone(),
          pessoa.placaVeiculo(), pessoa.matricula(), pessoa.turno(), pessoa.ativo());

      pessoas.add(inserted);

      return inserted;
    }

    @Override
    public void update(final Pessoa pessoa) throws SQLException
    {
      if (duplicateCpf)
      {
        throw new SQLIntegrityConstraintViolationException("Duplicate entry");
      }
    }

    @Override
    public void setAtivo(final long id, final boolean ativo) throws SQLException
    {
      pessoa = new Pessoa(pessoa.id(), pessoa.tipo(), pessoa.nome(), pessoa.cpf(),
          pessoa.telefone(), pessoa.placaVeiculo(),
          pessoa.matricula(), pessoa.turno(), ativo);
    }

    @Override
    public void deleteById(final long id) throws SQLException
    {}

    @Override
    public Optional<Pessoa> findById(final long id) throws SQLException
    {
      return Optional.of(pessoa);
    }

    @Override
    public List<Pessoa> findByTipo(final TipoPessoa tipo) throws SQLException
    {
      return List.of();
    }

    @Override
    public List<Pessoa> findAll() throws SQLException
    {
      return pessoas;
    }
  }

  private static final class FakeEstadiaDao implements EstadiaDao
  {
    private long clienteCancelado;

    @Override
    public void cancelCurrentAndFutureByCliente(final long clienteId) throws SQLException
    {
      clienteCancelado = clienteId;
    }

    @Override
    public Estadia insert(final Estadia estadia) throws SQLException
    {
      return estadia;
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
    public boolean existsOverlap(
        final long suiteId,
        final LocalDate entrada,
        final LocalDate saida,
        final long ignoreId) throws SQLException
    {
      return false;
    }

    @Override
    public List<Estadia> findAll() throws SQLException
    {
      return List.of();
    }
  }
}
