package br.edu.ifpr.palmas.hotel.view.layout;

import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JPanel;

import br.edu.ifpr.palmas.hotel.controller.EstadiaController;
import br.edu.ifpr.palmas.hotel.controller.PessoaController;
import br.edu.ifpr.palmas.hotel.controller.SuiteController;
import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties;
import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties.Property;
import br.edu.ifpr.palmas.hotel.view.event.EventBus;
import br.edu.ifpr.palmas.hotel.view.event.EventType;
import br.edu.ifpr.palmas.hotel.view.screens.ScreenId;
import br.edu.ifpr.palmas.hotel.view.screens.estadia.EstadiaPanel;
import br.edu.ifpr.palmas.hotel.view.screens.pessoa.PessoaPanel;
import br.edu.ifpr.palmas.hotel.view.screens.suite.SuitePanel;

/**
 * <h2>{@link ScreenPanel}</h2>
 *
 * Painel com {@link CardLayout} que alterna entre as telas da aplicação.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class ScreenPanel extends JPanel
{
  public ScreenPanel(
      final PessoaController pessoaController,
      final EstadiaController estadiaController,
      final SuiteController suiteController)
  {
    var layout = new CardLayout();
    var pessoaPage = new PessoaPanel(pessoaController);
    var estadiaPage = new EstadiaPanel(estadiaController, pessoaController, suiteController);
    var suitePage = new SuitePanel(suiteController);
    var size = new Dimension(
        ConfigProperties.getInt(Property.APPLICATION_WIDTH, 800),
        ConfigProperties.getInt(Property.APPLICATION_HEIGHT, 500));

    setLayout(layout);
    setPreferredSize(size);

    add(pessoaPage, ScreenId.PESSOA.id);
    add(estadiaPage, ScreenId.ESTADIA.id);
    add(suitePage, ScreenId.SUITE.id);

    EventBus.subscribe(EventType.SCREEN_PESSOA, e -> {
      layout.show(this, ScreenId.PESSOA.id);
      pessoaPage.refresh();
    });
    EventBus.subscribe(EventType.SCREEN_ESTADIA, e -> {
      layout.show(this, ScreenId.ESTADIA.id);
      estadiaPage.refresh();
    });
    EventBus.subscribe(EventType.SCREEN_SUITE, e -> {
      layout.show(this, ScreenId.SUITE.id);
      suitePage.refresh();
    });
  }
}
