package br.edu.ifpr.palmas.hotel.domain.estadia;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * <h2>{@link Estadia}</h2>
 *
 * Estadia de um cliente em uma suíte, registrada por um atendente. As datas de entrada e saída
 * definem o período cobrado por diária, e a situação é derivada delas ou do cancelamento.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 *
 * @see SituacaoEstadia
 */
public record Estadia(
    Long id,
    long suiteId,
    long clienteId,
    long atendenteId,
    LocalDate entrada,
    LocalDate saida,
    BigDecimal valorTotal,
    boolean cancelada)
{
  public long dias()
  {
    return ChronoUnit.DAYS.between(entrada, saida);
  }

  public SituacaoEstadia situacao(final LocalDate hoje)
  {
    if (cancelada)
    {
      return SituacaoEstadia.CANCELADA;
    }
    if (entrada.isAfter(hoje))
    {
      return SituacaoEstadia.AGENDADA;
    }
    if (saida.isBefore(hoje))
    {
      return SituacaoEstadia.FINALIZADA;
    }

    return SituacaoEstadia.ATIVA;
  }
}
