package br.edu.ifpr.palmas.hotel.domain.estadia;

/**
 * <h2>{@link SituacaoEstadia}</h2>
 *
 * Situação de uma estadia, derivada das datas de entrada e saída e do cancelamento.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 *
 * @see Estadia
 */
public enum SituacaoEstadia
{
  AGENDADA,
  ATIVA,
  FINALIZADA,
  CANCELADA
}
