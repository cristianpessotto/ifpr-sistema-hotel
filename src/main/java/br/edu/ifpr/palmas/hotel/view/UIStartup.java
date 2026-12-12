package br.edu.ifpr.palmas.hotel.view;

import java.awt.BorderLayout;

import br.edu.ifpr.palmas.hotel.controller.EstadiaController;
import br.edu.ifpr.palmas.hotel.controller.PessoaController;
import br.edu.ifpr.palmas.hotel.controller.SuiteController;
import br.edu.ifpr.palmas.hotel.infrastructure.persistence.JdbcEstadiaDao;
import br.edu.ifpr.palmas.hotel.infrastructure.persistence.JdbcPessoaDao;
import br.edu.ifpr.palmas.hotel.infrastructure.persistence.JdbcSuiteDao;
import br.edu.ifpr.palmas.hotel.view.event.EventBus;
import br.edu.ifpr.palmas.hotel.view.event.EventType;
import br.edu.ifpr.palmas.hotel.view.event.KeyboardShortcuts;
import br.edu.ifpr.palmas.hotel.view.layout.NavigationPanel;
import br.edu.ifpr.palmas.hotel.view.layout.ScreenPanel;
import br.edu.ifpr.palmas.hotel.view.layout.WindowFrame;

/**
 * <h2>{@link UIStartup}</h2>
 *
 * Monta a janela principal conectando os painéis de conteúdo e navegação.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class UIStartup
{
  private UIStartup()
  {}

  public static void start()
  {
    final var pessoaController = new PessoaController(new JdbcPessoaDao(), new JdbcEstadiaDao());
    final var estadiaController = new EstadiaController(new JdbcEstadiaDao(), new JdbcSuiteDao());
    final var suiteController = new SuiteController(new JdbcSuiteDao());

    final var window = new WindowFrame();
    final var screen = new ScreenPanel(pessoaController, estadiaController, suiteController);
    final var navigation = new NavigationPanel();

    window.add(screen, BorderLayout.CENTER);
    window.add(navigation, BorderLayout.NORTH);

    KeyboardShortcuts.addKeyEvent(window::toggleTheme);
    KeyboardShortcuts.addKeyEvent(window::focusWindow);

    window.open();
    EventBus.publish(EventType.SCREEN_ESTADIA, null);
  }
}
