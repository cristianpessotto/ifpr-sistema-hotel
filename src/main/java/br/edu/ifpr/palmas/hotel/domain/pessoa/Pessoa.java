package br.edu.ifpr.palmas.hotel.domain.pessoa;

/**
 * <h2>{@link Pessoa}</h2>
 *
 * Pessoa cadastrada no sistema, discriminada por {@link TipoPessoa}: cliente ou atendente. Os
 * campos específicos de cada papel ficam nulos quando não se aplicam.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 *
 * @see TipoPessoa
 * @see Turno
 */
public record Pessoa(
    Long id,
    TipoPessoa tipo,
    String nome,
    String cpf,
    String telefone,
    String placaVeiculo,
    String matricula,
    Turno turno,
    boolean ativo)
{
}
