package br.edu.ifpr.palmas.hotel.view.event;

import java.awt.Component;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Window;

/**
 * <h2>{@link KeyboardShortcuts}</h2>
 *
 * Centraliza o acesso ao foco atual e o registro de dispatchers globais de teclado.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class KeyboardShortcuts
{
  private final static KeyboardFocusManager MANAGER =
      KeyboardFocusManager.getCurrentKeyboardFocusManager();

  public static void addKeyEvent(final KeyEventDispatcher dispatcher)
  {
    MANAGER.addKeyEventDispatcher(dispatcher);
  }

  public static Component getFocusComponent()
  {
    return MANAGER.getFocusOwner();
  }

  public static Window getFocusWindow()
  {
    return MANAGER.getFocusedWindow();
  }
}
