package br.edu.ifpr.palmas.hotel.view.screens;

import br.edu.ifpr.palmas.hotel.view.layout.ScreenPanel;

/**
 * <h2>{@link ScreenId}</h2>
 *
 * Identificadores das telas registradas no {@link ScreenPanel}.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public enum ScreenId
{
  PESSOA("PESSOA"),
  ESTADIA("ESTADIA"),
  SUITE("SUITE"),
  MOUSE_EVENTS("MOUSE_EVENTS"),
  KEYBOARD_EVENTS("KEYBOARD_EVENTS");

  public final String id;

  private ScreenId(final String id)
  {
    this.id = id;
  }
}
