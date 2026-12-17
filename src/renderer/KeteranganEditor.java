/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package renderer;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JTable;
import javax.swing.JTextField;
/**
 *
 * @author Acer
 */
public class KeteranganEditor extends DefaultCellEditor{
    public KeteranganEditor() {
        super(buatTextField());
        setClickCountToStart(1); // 1x klik langsung bisa mengetik
    }

    private static JTextField buatTextField() {
        JTextField txtKet = new JTextField();
        txtKet.setFont(new Font("Poppins", Font.PLAIN, 14));
        txtKet.setBackground(Color.WHITE);
        txtKet.setForeground(new Color(40, 40, 40));
        txtKet.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10)); // tanpa garis hitam
        txtKet.putClientProperty("JTextField.placeholderText", "Berikan keterangan disini");
        return txtKet;
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        JTextField tf = (JTextField) super.getTableCellEditorComponent(
                table, value, isSelected, row, column);
        tf.setText(value == null ? "" : value.toString());
        return tf;
    }
}
