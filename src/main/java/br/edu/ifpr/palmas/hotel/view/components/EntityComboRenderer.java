package br.edu.ifpr.palmas.hotel.view.components;

import java.awt.Component;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;

import br.edu.ifpr.palmas.hotel.domain.pessoa.Pessoa;
import br.edu.ifpr.palmas.hotel.domain.suite.Suite;

/**
 * <h2>{@link EntityComboRenderer}</h2>
 *
 * Exibe entidades personalizadas pelos seus nomes em componentes de seleção.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class EntityComboRenderer extends DefaultListCellRenderer
{
  @Override
  public Component getListCellRendererComponent(
      final JList<?> list,
      final Object value,
      final int index,
      final boolean isSelected,
      final boolean cellHasFocus)
  {
    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

    if (value instanceof Suite suite)
    {
      setText(suite.numero() + " - " + suite.categoria());
    }
    else if (value instanceof Pessoa pessoa)
    {
      setText(pessoa.nome());
    }

    return this;
  }
}
