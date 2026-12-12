package br.edu.ifpr.palmas.hotel.view.screens.estadia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EstadiaDateTest
{
  @DisplayName("parse converte uma data válida")
  @Test
  void parseConvertsValidDate()
  {
    assertEquals(LocalDate.of(2026, 12, 13), EstadiaDate.parse("13/12/2026", "A entrada"));
  }

  @DisplayName("parse exige o campo preenchido")
  @Test
  void parseRejectsEmpty()
  {
    assertRejected(" ", "A entrada é obrigatória.");
  }

  @DisplayName("parse rejeita formato inválido")
  @Test
  void parseRejectsInvalidFormat()
  {
    assertThrows(IllegalArgumentException.class,
        () -> EstadiaDate.parse("13-12-2026", "A entrada"));
    assertThrows(IllegalArgumentException.class,
        () -> EstadiaDate.parse("aa/bb/cccc", "A entrada"));
  }

  @DisplayName("parse rejeita dia fora de 01 a 31")
  @Test
  void parseRejectsInvalidDay()
  {
    assertRejected("00/12/2026", "O dia deve estar entre 01 e 31.");
    assertRejected("32/12/2026", "O dia deve estar entre 01 e 31.");
  }

  @DisplayName("parse rejeita mês fora de 01 a 12")
  @Test
  void parseRejectsInvalidMonth()
  {
    assertRejected("13/00/2026", "O mês deve estar entre 01 e 12.");
    assertRejected("13/13/2026", "O mês deve estar entre 01 e 12.");
  }

  @DisplayName("parse rejeita ano anterior ao atual")
  @Test
  void parseRejectsPastYear()
  {
    assertRejected("13/12/" + (LocalDate.now().getYear() - 1),
        "O ano não pode ser anterior ao ano atual.");
  }

  @DisplayName("parse rejeita dia inexistente no mês")
  @Test
  void parseRejectsImpossibleDate()
  {
    assertThrows(IllegalArgumentException.class,
        () -> EstadiaDate.parse("31/02/2026", "A entrada"));
  }

  private static void assertRejected(final String text, final String message)
  {
    final var exception =
        assertThrows(IllegalArgumentException.class, () -> EstadiaDate.parse(text, "A entrada"));

    assertEquals(message, exception.getMessage());
  }
}
