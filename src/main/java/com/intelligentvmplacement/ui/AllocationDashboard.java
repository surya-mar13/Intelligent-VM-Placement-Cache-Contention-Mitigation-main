package com.intelligentvmplacement.ui;

import com.intelligentvmplacement.models.HostMachine;
import com.intelligentvmplacement.models.VirtualMachine;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AllocationDashboard extends JFrame {

    private final List<VirtualMachine> vms;

    private final List<HostMachine> hosts;

    private final Map<VirtualMachine, HostMachine> placement;

    public AllocationDashboard(
            List<VirtualMachine> vms,
            List<HostMachine> hosts,
            Map<VirtualMachine, HostMachine> placement) {

        super("Adaptive Bee Colony VM Allocation Dashboard");

        this.vms = vms;
        this.hosts = hosts;
        this.placement = new LinkedHashMap<>(placement);

        configureLookAndFeel();
        buildUi();
    }

    public void showDashboard() {
        SwingUtilities.invokeLater(() -> {
            setLocationRelativeTo(null);
            setVisible(true);
        });
    }

    private void buildUi() {

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setLayout(new BorderLayout(12, 12));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        header.setBackground(new Color(18, 24, 38));

        JLabel title = new JLabel("Adaptive Bee Colony VM Placement");
        title.setAlignmentX(LEFT_ALIGNMENT);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JLabel subtitle = new JLabel("VM and host allocation with readable names and resource usage");
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setForeground(new Color(210, 220, 235));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));

        JTable vmTable = new JTable(createVmTableModel());
        vmTable.setRowHeight(28);
        vmTable.setFillsViewportHeight(true);

        JTable hostTable = new JTable(createHostTableModel());
        hostTable.setRowHeight(28);
        hostTable.setFillsViewportHeight(true);

        JScrollPane vmScroll = new JScrollPane(vmTable);
        vmScroll.setBorder(BorderFactory.createTitledBorder("Virtual Machines"));

        JScrollPane hostScroll = new JScrollPane(hostTable);
        hostScroll.setBorder(BorderFactory.createTitledBorder("Host Machines"));

        JPanel tables = new JPanel(new java.awt.GridLayout(1, 2, 12, 12));
        tables.add(vmScroll);
        tables.add(hostScroll);

        center.add(tables, BorderLayout.CENTER);
        center.add(createSummaryPanel(), BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);

        JTextArea footer = new JTextArea(buildPlacementReport());
        footer.setEditable(false);
        footer.setLineWrap(true);
        footer.setWrapStyleWord(true);
        footer.setFont(new Font("Monospaced", Font.PLAIN, 13));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        footer.setBackground(new Color(248, 250, 252));

        JScrollPane footerScroll = new JScrollPane(footer);
        footerScroll.setBorder(BorderFactory.createTitledBorder("Placement Output"));
        footerScroll.setPreferredSize(new Dimension(1000, 180));

        add(footerScroll, BorderLayout.SOUTH);

        pack();
    }

    private JPanel createSummaryPanel() {

        JPanel summary = new JPanel();
        summary.setLayout(new BoxLayout(summary, BoxLayout.X_AXIS));
        summary.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        summary.add(createMetricCard("VMs", String.valueOf(vms.size())));
        summary.add(Box.createHorizontalStrut(12));
        summary.add(createMetricCard("Hosts", String.valueOf(hosts.size())));
        summary.add(Box.createHorizontalStrut(12));
        long placed = vms.stream().filter(vm -> placement.get(vm) != null).count();
        summary.add(createMetricCard("Placed", String.valueOf(placed)));
        summary.add(Box.createHorizontalStrut(12));
        summary.add(createMetricCard("Unplaced", String.valueOf(vms.size() - placed)));

        return summary;
    }

    private JPanel createMetricCard(String label, String value) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 218, 230)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        card.setBackground(Color.WHITE);

        JLabel labelWidget = new JLabel(label, SwingConstants.CENTER);
        labelWidget.setAlignmentX(CENTER_ALIGNMENT);
        labelWidget.setForeground(new Color(95, 105, 120));
        labelWidget.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel valueWidget = new JLabel(value, SwingConstants.CENTER);
        valueWidget.setAlignmentX(CENTER_ALIGNMENT);
        valueWidget.setForeground(new Color(17, 24, 39));
        valueWidget.setFont(new Font("SansSerif", Font.BOLD, 22));

        card.add(labelWidget);
        card.add(Box.createVerticalStrut(3));
        card.add(valueWidget);

        return card;
    }

    private DefaultTableModel createVmTableModel() {

        String[] columns = {
                "VM Name",
                "CPU",
                "RAM",
                "Storage",
                "Cache",
                "Assigned Host"
        };

        Object[][] rows = new Object[vms.size()][columns.length];

        for (int i = 0; i < vms.size(); i++) {

            VirtualMachine vm = vms.get(i);
            HostMachine host = placement.get(vm);

            rows[i][0] = vmName(vm);
            rows[i][1] = vm.getCpu();
            rows[i][2] = vm.getRam();
            rows[i][3] = vm.getStorage();
            rows[i][4] = String.format("%.2f", vm.getCacheRequirement());
            rows[i][5] = host == null ? "No Host" : hostName(host);
        }

        return new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private DefaultTableModel createHostTableModel() {

        String[] columns = {
                "Host Name",
                "CPU Used",
                "CPU Total",
                "RAM Used",
                "RAM Total",
                "Storage Used",
                "Storage Total",
                "Cache Used",
                "Cache Total"
        };

        Object[][] rows = new Object[hosts.size()][columns.length];

        for (int i = 0; i < hosts.size(); i++) {

            HostMachine host = hosts.get(i);

            long usedCpu = 0;
            long usedRam = 0;
            long usedStorage = 0;
            double usedCache = 0.0;

            for (VirtualMachine vm : host.getVmList()) {
                usedCpu += vm.getCpu();
                usedRam += vm.getRam();
                usedStorage += vm.getStorage();
                usedCache += vm.getCacheRequirement();
            }

            rows[i][0] = hostName(host);
            rows[i][1] = usedCpu;
            rows[i][2] = host.getTotalCpu();
            rows[i][3] = usedRam;
            rows[i][4] = host.getTotalRam();
            rows[i][5] = usedStorage;
            rows[i][6] = host.getTotalStorage();
            rows[i][7] = String.format("%.2f", usedCache);
            rows[i][8] = String.format("%.2f", host.getCacheCapacity());
        }

        return new DefaultTableModel(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private String buildPlacementReport() {

        StringBuilder builder = new StringBuilder();
        builder.append("Placement Report\n\n");

        for (VirtualMachine vm : vms) {
            HostMachine host = placement.get(vm);
            builder.append(vmName(vm))
                    .append(" -> ")
                    .append(host == null ? "No Host" : hostName(host))
                    .append('\n');
        }

        return builder.toString();
    }

    private String vmName(VirtualMachine vm) {
        return vm.getName();
    }

    private String hostName(HostMachine host) {
        return host.getName();
    }

    private void configureLookAndFeel() {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Use default Swing look and feel if system theme cannot be loaded.
        }
    }
}