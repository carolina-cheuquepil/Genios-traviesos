package cl.geniostraviesos.casino;

import cl.geniostraviesos.casino.db.Database;
import cl.geniostraviesos.casino.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        // Look & Feel Nimbus (incluido en Java 8)
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignore) {
            // si Nimbus no está disponible, se usa el L&F por defecto
        }

        // Inicializa la BD SQLite (crea archivo casino.db si no existe)
        Database.inicializar();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
