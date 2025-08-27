import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class Miza extends JFrame implements ActionListener {

    
    private final List<Steklenica> data = new ArrayList<>();
    private final SteklenicaTableModel tableModel = new SteklenicaTableModel(data);

    
    private final JComboBox<String> cbTip = new JComboBox<>(new String[]{"Steklenica", "PivskaSteklenica"});
    private final JTextField tfKap  = new JTextField("0.50");
    private final JTextField tfVol  = new JTextField("0.50");
    private final JCheckBox  chkOdprta = new JCheckBox("Odprta", false);

    
    private final JTextField tfZnamka = new JTextField("Laško Zlatorog");
    private final JTextField tfAlc    = new JTextField("4.9");
    private final JTextField tfTemp   = new JTextField("6");

    private final JButton btnSave  = new JButton("Dodaj");
    private final JButton btnClear = new JButton("Počisti");
    private final JButton btnDel   = new JButton("Izbriši izbrano");

    private final JTable table = new JTable(tableModel);

    public Miza() {
        super("Miza – seznam steklenic");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 540);
        setLocationRelativeTo(null);

        
        JPanel root = new JPanel(new BorderLayout(8,8));
        root.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        setContentPane(root);

        
        JPanel form = new JPanel(new GridLayout(0,2,6,6));
        form.add(new JLabel("Tip:"));            form.add(cbTip);
        form.add(new JLabel("Kapaciteta [L]:")); form.add(tfKap);
        form.add(new JLabel("Volumen [L]:"));    form.add(tfVol);
        form.add(new JLabel("Stanje:"));         form.add(chkOdprta);
        form.add(new JLabel("Znamka (pivo):"));  form.add(tfZnamka);
        form.add(new JLabel("Alkohol %:"));      form.add(tfAlc);
        form.add(new JLabel("Temperatura °C:")); form.add(tfTemp);
        root.add(form, BorderLayout.NORTH);

        
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        root.add(new JScrollPane(table), BorderLayout.CENTER);

        
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(btnSave); buttons.add(btnClear); buttons.add(btnDel);
        root.add(buttons, BorderLayout.SOUTH);

        
        btnSave.addActionListener(this);
        btnClear.addActionListener(this);
        btnDel.addActionListener(this);
        cbTip.addItemListener(e -> enableBeerFields());
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) { if (!e.getValueIsAdjusting()) loadSelection(); }
        });

        enableBeerFields();
        seedDemo(); 
    }

    
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btnSave) onSaveOrUpdate();
        else if (src == btnClear) { table.clearSelection(); clearForm(); }
        else if (src == btnDel) onDelete();
    }

    
    private void enableBeerFields() {
        boolean beer = "PivskaSteklenica".equals(cbTip.getSelectedItem());
        tfZnamka.setEnabled(beer);
        tfAlc.setEnabled(beer);
        tfTemp.setEnabled(beer);
    }

    private void loadSelection() {
        int i = table.getSelectedRow();
        if (i < 0) { btnSave.setText("Dodaj"); return; }
        Steklenica s = data.get(i);
        tfKap.setText(fmt(s.getKapaciteta()));
        tfVol.setText(fmt(s.getVolumen()));
        chkOdprta.setSelected(s.jeOdprta());
        if (s instanceof PivskaSteklenica p) {
            cbTip.setSelectedItem("PivskaSteklenica");
            tfZnamka.setText(p.getZnamka());
            tfAlc.setText(fmt(p.getAlkohol()));
            tfTemp.setText(fmt(p.getTemperatura()));
        } else {
            cbTip.setSelectedItem("Steklenica");
            tfZnamka.setText("Laško Zlatorog"); tfAlc.setText("4.9"); tfTemp.setText("6");
        }
        enableBeerFields();
        btnSave.setText("Ažuriraj");
    }

    private void onSaveOrUpdate() {
        try {
            String tip = String.valueOf(cbTip.getSelectedItem());
            double kap = parseDouble(tfKap, "Kapaciteta mora biti število > 0.");
            double vol = parseDouble(tfVol, "Volumen mora biti število ≥ 0.");
            boolean odprta = chkOdprta.isSelected();

            Steklenica obj;
            if ("Steklenica".equals(tip)) {
                obj = new Steklenica(kap, vol, odprta);
            } else {
                String znamka = requireText(tfZnamka, "Znamka ne sme biti prazna.");
                double alc    = parseDouble(tfAlc, "Alkohol % mora biti v [0..100].");
                double temp   = parseDouble(tfTemp, "Temperatura mora biti realno število.");
                
                PivskaSteklenica p = new PivskaSteklenica(kap, znamka, alc, temp);
                if (Math.abs(vol - kap) > 1e-9) {
                    p.odpri();
                    if (vol < kap) p.izloci(kap - vol); else p.napolni(vol - kap);
                }
                if (odprta) p.odpri(); else if (p.jeOdprta()) p.zapri();
                obj = p;
            }

            int i = table.getSelectedRow();
            if (i >= 0) {           // update
                tableModel.updateAt(i, obj);
                btnSave.setText("Dodaj");
                table.clearSelection();
            } else {                // insert
                tableModel.add(obj);
            }
            clearForm();

        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Napaka", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDelete() {
        int i = table.getSelectedRow();
        if (i < 0) return;
        if (JOptionPane.showConfirmDialog(this, "Res izbrišem izbrano?",
                "Potrditev", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            tableModel.removeAt(i);
            clearForm();
        }
    }

    private void clearForm() {
        cbTip.setSelectedIndex(0);
        tfKap.setText("0.50");
        tfVol.setText("0.50");
        chkOdprta.setSelected(false);
        tfZnamka.setText("Laško Zlatorog");
        tfAlc.setText("4.9");
        tfTemp.setText("6");
        enableBeerFields();
    }

    private double parseDouble(JTextField tf, String msgIfFail) {
        try { return Double.parseDouble(tf.getText().trim().replace(',', '.')); }
        catch (NumberFormatException e) { throw new IllegalArgumentException(msgIfFail); }
    }
    private String requireText(JTextField tf, String msgIfEmpty) {
        String s = tf.getText().trim(); if (s.isBlank()) throw new IllegalArgumentException(msgIfEmpty); return s;
    }
    private String fmt(double d) { return String.format(java.util.Locale.US, "%.2f", d); }

    private void seedDemo() {
        tableModel.add(new Steklenica(1.0, 0.25, false));
        tableModel.add(new Steklenica(0.75, 0.50, true));
        tableModel.add(new PivskaSteklenica(0.50, "Laško Zlatorog", 4.9, 6));
        tableModel.add(new PivskaSteklenica(0.33, "Heineken", 5.0, 7));
    }

    
    static class SteklenicaTableModel extends DefaultTableModel {
        private final String[] COLS = {"Tip","Kap[L]","Vol[L]","Odprta","Znamka","Alc %","Temp °C"};
        private final List<Steklenica> data;

        SteklenicaTableModel(List<Steklenica> data){
            super(new Object[0][0], new String[]{"Tip","Kap[L]","Vol[L]","Odprta","Znamka","Alc %","Temp °C"});
            this.data = data;
        }

        
        private Object[] rowOf(Steklenica s){
            if (s instanceof PivskaSteklenica p)
                return new Object[]{"Pivska", p.getKapaciteta(), p.getVolumen(),
                        p.jeOdprta() ? "DA":"NE", p.getZnamka(), p.getAlkohol(), p.getTemperatura()};
            return new Object[]{"Navadna", s.getKapaciteta(), s.getVolumen(),
                    s.jeOdprta() ? "DA":"NE", "—", null, null};
        }

        
        void add(Steklenica s){ data.add(s); super.addRow(rowOf(s)); }
        void updateAt(int idx, Steklenica s){
            data.set(idx, s);
            Object[] r = rowOf(s);
            for (int c=0;c<COLS.length;c++) super.setValueAt(r[c], idx, c);
        }
        void removeAt(int idx){ data.remove(idx); super.removeRow(idx); }
        Steklenica getAt(int idx){ return data.get(idx); }

        @Override public boolean isCellEditable(int r, int c){ return false; } 
        @Override public Class<?> getColumnClass(int c){
            return switch (c){
                case 1,2,5,6 -> Double.class;
                default -> String.class;
            };
        }
    }
}
