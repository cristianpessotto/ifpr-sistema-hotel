package br.edu.ifpr.palmas.hotel.domain.suite;

import java.math.BigDecimal;

/**
 * <h2>{@link Suite}</h2>
 *
 * Suíte do hotel, com categoria, valor da diária e situação atual.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 *
 * @see CategoriaSuite
 * @see SituacaoSuite
 */
public record Suite(
    Long id,
    int numero,
    CategoriaSuite categoria,
    BigDecimal valorDiaria,
    SituacaoSuite situacao)
{
}
