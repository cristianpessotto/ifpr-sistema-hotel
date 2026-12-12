package br.edu.ifpr.palmas.hotel.view.layout;

import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.ImageIcon;
import javax.swing.JFrame;

import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ClasspathResources;
import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties;
import br.edu.ifpr.palmas.hotel.infrastructure.configuration.ConfigProperties.Property;
import br.edu.ifpr.palmas.hotel.view.event.KeyboardShortcuts;
import br.edu.ifpr.palmas.hotel.view.style.Themes;

/**
 * <h2>{@link WindowFrame}</h2>
 *
 * Janela principal da aplicação, que hospeda os painéis e os atalhos globais.
 *
 * @author Cristian Pessotto
 * @author Luiz Gustavo Mascarello Tibola
 */
public final class WindowFrame extends JFrame
{
  public WindowFrame()
  {
    setTitle(ConfigProperties.get(Property.APPLICATION_NAME));
    setDefaultCloseOperation(EXIT_ON_CLOSE);

    var image = ConfigProperties.get(Property.APPLICATION_LOGO);

    if (image != null && !image.isEmpty())
    {
      setIconImage(new ImageIcon(ClasspathResources.url(image)).getImage());
    }

    getContentPane().addMouseListener(new MouseAdapter()
    {
      public void mousePressed(MouseEvent e)
      {
        requestFocus();
      }
    });

    addWindowListener(new WindowAdapter()
    {
      public void windowActivated(WindowEvent e)
      {
        requestFocusInWindow();
      }
    });
  }

  public void open()
  {
    pack();
    setLocationRelativeTo(null);
    setVisible(true);
  }

  public boolean toggleTheme(KeyEvent e)
  {
    if (e.getID() != KeyEvent.KEY_RELEASED) return false;
    if (e.getKeyCode() != KeyEvent.VK_T || !e.isControlDown()) return false;
    if (!equals(KeyboardShortcuts.getFocusWindow())) return false;

    Themes.toggleTheme();

    return true;
  }

  public boolean focusWindow(KeyEvent e)
  {
    if (e.getID() != KeyEvent.KEY_RELEASED) return false;
    if (e.getKeyCode() != KeyEvent.VK_ESCAPE) return false;
    if (!equals(KeyboardShortcuts.getFocusWindow())) return false;

    requestFocusInWindow();

    return true;
  }
}
