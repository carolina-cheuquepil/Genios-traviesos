package cl.geniostraviesos.casino.ui;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("Casino Genios Traviesos · Punto de Venta");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(crearCabecera(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.PLAIN, 13f));
        tabs.addTab("  Punto de Venta  ", new PuntoVentaPanel());
        tabs.addTab("  Historial  ",     new HistorialPanel());
        tabs.addTab("  Estudiantes  ",   new EstudiantesPanel());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel crearCabecera() {
        JPanel cab = new JPanel(new BorderLayout());
        cab.setBackground(new Color(30, 58, 138));
        cab.setBorder(BorderFactory.createEmptyBorder(14, 22, 14, 22));

        JLabel titulo = new JLabel("Casino · Colegio Genios Traviesos");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        cab.add(titulo, BorderLayout.WEST);

        JLabel sub = new JLabel("Sistema de Tarjeta Prepago · v1.0");
        sub.setForeground(new Color(200, 210, 240));
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setHorizontalAlignment(SwingConstants.RIGHT);
        cab.add(sub, BorderLayout.EAST);

        return cab;
    }
}
