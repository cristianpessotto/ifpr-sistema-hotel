package br.edu.ifpr.palmas.hotel.view.screens.estadia;

import java.time.DateTimeException;
import java.time.LocalDate;

/**
 * <h2>{@link EstadiaDate}</h2>
 *
 * Valida e converte as datas de entrada e saída da estadia ({@code dd/MM/yyyy}).
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class EstadiaDate
{
  private EstadiaDate()
  {}

  public static LocalDate parse(final String text, final String fieldName)
  {
    if (text == null || text.isBlank())
    {
      throw new IllegalArgumentException(fieldName + " é obrigatória.");
    }

    final var parts = text.trim().split("/");

    if (parts.length != 3)
    {
      throw invalidFormat(text);
    }

    final int day;
    final int month;
    final int year;

    try
    {
      day = Integer.parseInt(parts[0]);
      month = Integer.parseInt(parts[1]);
      year = Integer.parseInt(parts[2]);
    }
    catch (final NumberFormatException e)
    {
      throw invalidFormat(text);
    }

    if (day < 1 || day > 31)
    {
      throw new IllegalArgumentException("O dia deve estar entre 01 e 31.");
    }
    if (month < 1 || month > 12)
    {
      throw new IllegalArgumentException("O mês deve estar entre 01 e 12.");
    }
    if (year < LocalDate.now().getYear())
    {
      throw new IllegalArgumentException("O ano não pode ser anterior ao ano atual.");
    }

    try
    {
      return LocalDate.of(year, month, day);
    }
    catch (final DateTimeException e)
    {
      throw new IllegalArgumentException("Data inválida: " + text + ".", e);
    }
  }

  private static IllegalArgumentException invalidFormat(final String text)
  {
    return new IllegalArgumentException(
        "A data deve estar no formato dd/MM/yyyy: " + text + ".");
  }
}
