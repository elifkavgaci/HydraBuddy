package ui;

import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JTextField;

public class PlaceHolderTextField extends JTextField{
    private String tempholder;

    public PlaceHolderTextField(String str){
        this.tempholder = str;
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        if(tempholder!=null && getText().isEmpty()){
            g.setColor(Color.GRAY);
            g.drawString(tempholder, 10, getHeight()/2+5);
        }
       
    }
}
