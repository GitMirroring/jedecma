/*
 * Stat1.java - very basic tumor statistics
 *
 * Copyright (c) 2025 Stefano Marchetti
 *
 * This file is part of Jedecma - breast ultrasound examinations archiving software
 *
 * Jedecma is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Jedecma is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Jedecma.  If not, see <http://www.gnu.org/licenses/>.
 *
*/

package jedecma;

import java.awt.Container;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import javax.print.PrintService;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.print.attribute.standard.MediaSizeName;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import au.com.bytecode.opencsv.CSVWriter;

public class Stat1 implements Menuable {
  private MyJlabel pcsd, seld, perc;
  private static String pcsString = Jedecma.localMessagesBundle.getString("SEARCH");
  private static String prtString = Jedecma.localMessagesBundle.getString("PRINT");
  private static String expString = Jedecma.localMessagesBundle.getString("EXPORT_EDECMA");
  private String queryToPrint;
  private JButton pcsBut, prtBut, expBut;
  private JPanel mainPan, qryPan, butPan;
  private MyJTextField dgneco, tmvoluFrom, tmvoluTo, tmdimeFrom, tmdimeTo;
  private MyJComboBox tmcono, tmmarg, tmattn, tmmica, tmcoop, tmdopp, isteco, citeco;
  private JCheckBox dgnecoExact;
  int fileCnt = 0;

  public Stat1 ()  {
  }

  @Override
public void start() {
    doGui(Jedecma.mainPan);
    // mainPan.setPreferredSize(Jedecma.mainPan.getSize());

    GridBagLayout gb = new GridBagLayout();
    GridBagConstraints gbc = new GridBagConstraints();

    Uti1.bldConst(gbc, 0, 0, 1, 1, 1, 1, GridBagConstraints.NORTH, GridBagConstraints.BOTH);
    gb.setConstraints(mainPan, gbc);
    Jedecma.mainPan.setLayout(gb);
    Jedecma.mainPan.add(mainPan);

    Jedecma.mf.pack();
    Jedecma.mf.setVisible(true);
  }

  public void doGui(Container contPan) { // serve contPan?
  int cbw = 7;
  mainPan = new JPanel();
  GridBagLayout gbMPan = new GridBagLayout();
  GridBagConstraints gbcMPan = new GridBagConstraints();
  mainPan.setLayout(gbMPan);

  qryPan = new JPanel();
  qryPan.setBorder(BorderFactory.createTitledBorder(" "
		  + Jedecma.localMessagesBundle.getString("STAT1_TIT")
		  + " "
		  ));
  Uti1.bldConst(gbcMPan, 0, 0, 1, 10, 1, 1, GridBagConstraints.NORTH, GridBagConstraints.BOTH);
  gbMPan.setConstraints(qryPan, gbcMPan);
  mainPan.add(qryPan);

  butPan = new JPanel(new FlowLayout(FlowLayout.LEFT));
  Uti1.bldConst(gbcMPan, 0, 11, GridBagConstraints.REMAINDER, 1, 1, 0, GridBagConstraints.NORTH, GridBagConstraints.HORIZONTAL);
  gbMPan.setConstraints(butPan, gbcMPan);
  mainPan.add(butPan);

  pcsBut = new JButton(pcsString);
  pcsBut.setMnemonic(KeyEvent.VK_C);
  pcsBut.addActionListener(new QryListener());
  pcsBut.setActionCommand(pcsString);
  butPan.add(pcsBut);

  prtBut = new JButton(prtString);
  prtBut.addActionListener(new PrtListener());
  prtBut.setActionCommand(prtString);
  prtBut.setMnemonic(KeyEvent.VK_P);
  prtBut.setEnabled(false);
  butPan.add(prtBut);

  expBut = new JButton(expString);
  expBut.addActionListener(new ExpListener());
  expBut.setActionCommand(expString);
  expBut.setMnemonic(KeyEvent.VK_X);
  expBut.setEnabled(false);
  butPan.add(expBut);

  GridBagLayout gbQPan = new GridBagLayout();
  GridBagConstraints gbcQPan = new GridBagConstraints();
  qryPan.setLayout(gbQPan);

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("ECO_DIAG"));
  Uti1.bldConst(gbcQPan, 0, 0, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  dgneco = new MyJTextField (20, "", new float[]{}, 7);
  dgneco.addFocusListener(new CtrTextField());
  Uti1.bldConst(gbcQPan, 8, 0, 14, 1, 1, 0);
  gbQPan.setConstraints(dgneco, gbcQPan);
  qryPan.add(dgneco);
  }

  {
  dgnecoExact = new JCheckBox(Jedecma.localMessagesBundle.getString("EXACT"));
  dgnecoExact.setSelected(false);
  Uti1.bldConst(gbcQPan, 22, 0, 4, 1, 1, 0);
  gbQPan.setConstraints(dgnecoExact, gbcQPan);
  qryPan.add(dgnecoExact);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("TUM_VOL_START"));
  Uti1.bldConst(gbcQPan, 0, 1, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmvoluFrom = new MyJTextField (4, String.valueOf(0), new float[]{0, 999}, 2);
  tmvoluFrom.addFocusListener(new CtrTextField());
  Uti1.bldConst(gbcQPan, 8, 1, 4, 1, 0, 0, GridBagConstraints.NORTHWEST, 0);
  gbQPan.setConstraints(tmvoluFrom, gbcQPan);
  qryPan.add(tmvoluFrom);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("TUM_VOL_END"));
  Uti1.bldConst(gbcQPan, 12, 1, 1, 1, 0, 0, GridBagConstraints.EAST, GridBagConstraints.HORIZONTAL);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmvoluTo = new MyJTextField (4, String.valueOf(0), new float[]{0, 999}, 2);
  tmvoluTo.addFocusListener(new CtrTextField());
  Uti1.bldConst(gbcQPan, 14, 1, 4, 1, 0, 0, GridBagConstraints.NORTHWEST, 0);
  gbQPan.setConstraints(tmvoluTo, gbcQPan);
  qryPan.add(tmvoluTo);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("TUM_DIM_START"));
  Uti1.bldConst(gbcQPan, 0, 2, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmdimeFrom = new MyJTextField (4, String.valueOf(0), new float[]{0, 999}, 2);
  tmdimeFrom.addFocusListener(new CtrTextField());
  Uti1.bldConst(gbcQPan, 8, 2, 4, 1, 0, 0, GridBagConstraints.NORTHWEST, 0);
  gbQPan.setConstraints(tmdimeFrom, gbcQPan);
  qryPan.add(tmdimeFrom);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("TUM_DIM_END"));
  Uti1.bldConst(gbcQPan, 12, 2, 1, 1, 0, 0, GridBagConstraints.EAST, GridBagConstraints.HORIZONTAL);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmdimeTo = new MyJTextField (4, String.valueOf(0), new float[]{0, 999}, 2);
  tmdimeTo.addFocusListener(new CtrTextField());
  Uti1.bldConst(gbcQPan, 14, 2, 4, 1, 0, 0, GridBagConstraints.NORTHWEST, 0);
  gbQPan.setConstraints(tmdimeTo, gbcQPan);
  qryPan.add(tmdimeTo);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("SHADOW_CONE"));
  Uti1.bldConst(gbcQPan, 0, 3, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmcono = new MyJComboBox(new String[] {
		  "0=" + Jedecma.localMessagesBundle.getString("CB_NA"),
		  "1=" + Jedecma.localMessagesBundle.getString("CB_NO"),
		  "2=" + Jedecma.localMessagesBundle.getString("CB_YES")
		  }, String.valueOf(0));
  Uti1.bldConst(gbcQPan, 8, 3, cbw, 1, 1, 0);
  gbQPan.setConstraints(tmcono, gbcQPan);
  qryPan.add(tmcono);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("MARGINS"));
  Uti1.bldConst(gbcQPan, 0, 4, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmmarg = new MyJComboBox(new String[] {
		  "0=" + Jedecma.localMessagesBundle.getString("CB_NA"),
		  "1=" + Jedecma.localMessagesBundle.getString("MARGINS_REG"),
		  "2=" + Jedecma.localMessagesBundle.getString("MARGINS_IRR"),
		  "3=" + Jedecma.localMessagesBundle.getString("MARGINS_JAG"),
		  "4=" + Jedecma.localMessagesBundle.getString("MARGINS_INF")
		  }, String.valueOf(0));
  Uti1.bldConst(gbcQPan, 8, 4, cbw, 1, 1, 0);
  gbQPan.setConstraints(tmmarg, gbcQPan);
  qryPan.add(tmmarg);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("ATTENUAT"));
  Uti1.bldConst(gbcQPan, 0, 5, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmattn = new MyJComboBox(new String[] {
		  "0=" + Jedecma.localMessagesBundle.getString("CB_NA"),
		  "1=" + Jedecma.localMessagesBundle.getString("ATTENUAT_NONE"),
		  "2=" + Jedecma.localMessagesBundle.getString("ATTENUAT_LOW"),
		  "3=" + Jedecma.localMessagesBundle.getString("ATTENUAT_MID"),
	      "4=" + Jedecma.localMessagesBundle.getString("ATTENUAT_HIGH")
	      }, String.valueOf(0));
  Uti1.bldConst(gbcQPan, 8, 5, cbw, 1, 1, 0);
  gbQPan.setConstraints(tmattn, gbcQPan);
  qryPan.add(tmattn);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("MICROCAL"));
  Uti1.bldConst(gbcQPan, 0, 6, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmmica = new MyJComboBox(new String[] {
		  "0=" + Jedecma.localMessagesBundle.getString("CB_NA"),
		  "1=" + Jedecma.localMessagesBundle.getString("CB_NO"),
		  "2=" + Jedecma.localMessagesBundle.getString("CB_YES")
		  }, String.valueOf(0));
  Uti1.bldConst(gbcQPan, 8, 6, cbw, 1, 1, 0);
  gbQPan.setConstraints(tmmica, gbcQPan);
  qryPan.add(tmmica);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("COOPER"));
  Uti1.bldConst(gbcQPan, 0, 7, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmcoop = new MyJComboBox(new String[] {
		  "0=" + Jedecma.localMessagesBundle.getString("CB_NA"),
		  "1=" + Jedecma.localMessagesBundle.getString("COOPER_NORM"),
		  "2=" + Jedecma.localMessagesBundle.getString("COOPER_DIST"),
		  "3=" + Jedecma.localMessagesBundle.getString("COOPER_INTER"),
		  }, String.valueOf(0));
  Uti1.bldConst(gbcQPan, 8, 7, cbw, 1, 1, 0);
  gbQPan.setConstraints(tmcoop, gbcQPan);
  qryPan.add(tmcoop);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("DOPPLER"));
  Uti1.bldConst(gbcQPan, 0, 8, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  tmdopp = new MyJComboBox(new String[] {
		  "0=" + Jedecma.localMessagesBundle.getString("CB_NA"),
		  "1=" + Jedecma.localMessagesBundle.getString("DOPPLER_BEN"),
		  "2=" + Jedecma.localMessagesBundle.getString("DOPPLER_SUSP"),
		  "3=" + Jedecma.localMessagesBundle.getString("DOPPLER_MAL")
		  }, String.valueOf(0));
  Uti1.bldConst(gbcQPan, 8, 8, cbw, 1, 1, 0);
  gbQPan.setConstraints(tmdopp, gbcQPan);
  qryPan.add(tmdopp);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("ECODGN_EQ_ISTECO"));
  Uti1.bldConst(gbcQPan, 0, 9, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  isteco = new MyJComboBox(new String[] {
		  "0=" + Jedecma.localMessagesBundle.getString("CB_NA"),
		  "1=" + Jedecma.localMessagesBundle.getString("CB_NO"),
		  "2=" + Jedecma.localMessagesBundle.getString("CB_YES")
		  }, String.valueOf(0));
  Uti1.bldConst(gbcQPan, 8, 9, cbw, 1, 1, 0);
  gbQPan.setConstraints(isteco, gbcQPan);
  qryPan.add(isteco);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("ECODGN_EQ_CITECO"));
  Uti1.bldConst(gbcQPan, 0, 10, 8, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  citeco = new MyJComboBox(new String[] {
		  "0=" + Jedecma.localMessagesBundle.getString("CB_NA"),
		  "1=" + Jedecma.localMessagesBundle.getString("CB_NO"),
		  "2=" + Jedecma.localMessagesBundle.getString("CB_YES")
          }, String.valueOf(0));
  Uti1.bldConst(gbcQPan, 8, 10, cbw, 1, 1, 0);
  gbQPan.setConstraints(citeco, gbcQPan);
  qryPan.add(citeco);
  }

  {
  MyJlabel lab = new MyJlabel("    ");
  Uti1.bldConst(gbcQPan, 0, 11, 2, 1, 0, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("PROCESSED"));
  Uti1.bldConst(gbcQPan, 0, 12, 6, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  pcsd = new MyJlabel("0");
  pcsd.setBorder(BorderFactory.createLoweredBevelBorder());
  Uti1.bldConst(gbcQPan, 6, 12, 5, 1, 1, 0);
  gbQPan.setConstraints(pcsd, gbcQPan);
  qryPan.add(pcsd);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("SELECTED"));
  Uti1.bldConst(gbcQPan, 11, 12, 5, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  seld = new MyJlabel("0");
  seld.setBorder(BorderFactory.createLoweredBevelBorder());
  Uti1.bldConst(gbcQPan, 16, 12, 5, 1, 1, 0);
  gbQPan.setConstraints(seld, gbcQPan);
  qryPan.add(seld);
  }

  {
  MyJlabel lab = new MyJlabel(Jedecma.localMessagesBundle.getString("PERC"));
  Uti1.bldConst(gbcQPan, 21, 12, 4, 1, 1, 0);
  gbQPan.setConstraints(lab, gbcQPan);
  qryPan.add(lab);
  perc = new MyJlabel("0.00");
  perc.setBorder(BorderFactory.createLoweredBevelBorder());
  Uti1.bldConst(gbcQPan, 25, 12, 5, 1, 1, 0);
  gbQPan.setConstraints(perc, gbcQPan);
  qryPan.add(perc);
  }

} //




    @Override
	public void stop ()  {
      Jedecma.mainPan.remove(mainPan);
      Jedecma.mf.repaint();
  }


  class QryListener implements ActionListener {
    @Override
	public void actionPerformed(ActionEvent e) {
     expBut.setEnabled(false);
     prtBut.setEnabled(false);

     float percent;
     ResultSet rSet;
     String q;

     long all, selected;
     all = 0;
     q = "SELECT count(*) FROM EDECMA WHERE numarc is NOT NULL";
     rSet = Jedecma.dbmgr.executeQuery(q);
     try {
       if (rSet.next()) {
         //all = rSet.getInt("count(*)");
    	   all = rSet.getInt(1);
       }
     } catch (SQLException ex) {
       System.err.println(ex);
       Uti1.error(Jedecma.localMessagesBundle.getString("SQL_ERROR"), true);
     }

      q = "";
      {
        dgneco.setText(dgneco.getText().trim());
        String s = Uti1.escape(dgneco.getText()); // in MySQL LIKE e' case-insensitive per default!
	if ( s.length() > 0) {
          if (dgnecoExact.isSelected()) {
            q += " AND dgneco = '" + s + "'";
          } else {
            q += " AND dgneco like '%" + s +"%'";
          }
	}
      }

      {
        double n = Double.parseDouble(tmvoluFrom.getText());
        if ( n > 0) {
	      double eps = 1.0e-6;
	       n -= eps;
           q += " AND tmvolu > " + String.valueOf(n);
        }
      }

      {
        double n = Double.parseDouble(tmvoluTo.getText());
        if ( n > 0) {
	      double eps = 1.0e-6;
	      n += eps;
          q += " AND tmvolu < " + String.valueOf(n);
        }
      }

      {
        double n = Double.parseDouble(tmdimeFrom.getText());
        if ( n > 0) {
  	      double eps = 1.0e-6;
  	      n -= eps;
          q += " AND MAXDIM(tmdime) > " + String.valueOf(n);
        }
      }

      {
          double n = Double.parseDouble(tmdimeTo.getText());
          if ( n > 0) {
    	      double eps = 1.0e-6;
    	      n += eps;
            q += " AND MAXDIM(tmdime) <= " + String.valueOf(n);
          }
        }

      {
        int n = Integer.parseInt(tmcono.getInpValue());
        if ( n > 0) {
          q += " AND tmcono = " + String.valueOf(n);
        }
      }

      {
        int n = Integer.parseInt(tmmarg.getInpValue());
        if ( n > 0) {
          q += " AND tmmarg = " + String.valueOf(n);
        }
      }

      {
        int n = Integer.parseInt(tmattn.getInpValue());
        if ( n > 0) {
          q += " AND tmattn = " + String.valueOf(n);
        }
      }

      {
        int n = Integer.parseInt(tmmica.getInpValue());
        if ( n > 0) {
          q += " AND tmmica = " + String.valueOf(n);
        }
      }

      {
        int n = Integer.parseInt(tmcoop.getInpValue());
        if ( n > 0) {
          q += " AND tmcoop = " + String.valueOf(n);
        }
      }

      {
        int n = Integer.parseInt(tmdopp.getInpValue());
        if ( n > 0) {
          q += " AND tmdopp = " + String.valueOf(n);
        }
      }

      {
        int n = Integer.parseInt(isteco.getInpValue());
        if ( n > 0) {
          q += " AND isteco = " + String.valueOf(n);
        }
      }

      {
        int n = Integer.parseInt(citeco.getInpValue());
        if ( n > 0) {
          q += " AND citeco = " + String.valueOf(n);
        }
      }

     queryToPrint = q;
     q = "SELECT count(*) FROM EDECMA WHERE numarc is NOT NULL" + q;

     selected = 0;
     rSet = Jedecma.dbmgr.executeQuery(q);
     try {
       if (rSet.next()) {
         //selected = rSet.getInt("count(*)");
    	   selected = rSet.getInt(1);
       }
     } catch (SQLException ex) {
       System.err.println(ex);
       Uti1.error("SQL error", true);
     }

     System.out.println("all = " + all +" selected = " + selected);
     percent = ((float) selected) / (float) all;
     percent = percent * 100000;
     percent = Math.round(percent);
     percent =  percent / 1000;

     perc.setText(String.valueOf(percent));
     pcsd.setText(String.valueOf(all));
     seld.setText(String.valueOf(selected));

     if ( selected > 0 ) {
       prtBut.setEnabled(true);
       expBut.setEnabled(true);
     }
     seld.repaint();

    }

  }

   class PrtListener implements ActionListener {
     @Override
	public void actionPerformed(ActionEvent e) {
       String q = queryToPrint;
       ResultSet rSet;
       MyTxtPageSet pageSet = new MyTxtPageSet();
       pageSet.setHeader (
    		   Jedecma.localMessagesBundle.getString("STAT1_TIT"),
    		   Jedecma.localMessagesBundle.getString("STAT1_HDR")
    		   );

       q = "SELECT numarc, datesa, cognom, datnas, ecbprv, dgneco FROM EDECMA WHERE numarc is NOT NULL" + q + " ORDER by numarc";
       rSet = Jedecma.dbmgr.executeQuery(q);

       java.util.Date wDate;
       try {
         ResultSetMetaData md = rSet.getMetaData();
         while (rSet.next()) {
	   String line = "";
	   line += Uti1.rightSet(String.valueOf(rSet.getInt("numarc")), 6, '0');
	   line += ' ';
	   try {
	     wDate = rSet.getDate("datesa");
	   } catch (java.sql.SQLException ex) {
             wDate = Uti1.string2Date ("0000-00-00");
           }
	   line += Uti1.date2String(wDate);
	   line += ' ';
	   line += Uti1.leftSet(rSet.getString("cognom"), 30, ' ');
	   line += ' ';
	   try {
	     wDate = rSet.getDate("datnas");
	   } catch (java.sql.SQLException ex) {
             wDate = Uti1.string2Date ("0000-00-00");
           }
	   line += Uti1.date2String(wDate);
	   line += ' ';
	   line += Uti1.leftSet(rSet.getString("ecbprv"), 4, ' ');
	   line += ' ';
	   line += Uti1.leftSet(rSet.getString("dgneco"), 30, ' ');
	   pageSet.writeLine(line);
         }
       } catch (SQLException ex) {
         System.err.println(ex);
         Uti1.error("SQL error", true);
       }

       pageSet.writeLine(
    		   String.valueOf(seld.getText())
    		   + " " + Jedecma.localMessagesBundle.getString("STAT_FTR"));
       pageSet.writeLine(
    		   Jedecma.localMessagesBundle.getString("PROCESSED")
    		   + ": " + String.valueOf(pcsd.getText())
    		   + " " + Jedecma.localMessagesBundle.getString("PERC")
    		   + ": " + String.valueOf(perc.getText()));

       pageSet.writeLine("*END*");

       PrintRequestAttributeSet aset = new HashPrintRequestAttributeSet();
       aset.add(MediaSizeName.ISO_A4);
       aset.add(new Copies(1));
       PrinterJob printerJob = PrinterJob.getPrinterJob();
       PrintService[] pservices =PrinterJob.lookupPrintServices();
       if (pservices.length > 0) {
	 System.out.println("selected printer "+ pservices[0]);
	 printerJob.setPageable(pageSet.book);
	 try {
	   printerJob.setPrintService(pservices[0]);
	   if  (printerJob.printDialog(aset)) {
	     printerJob.print(aset);
	   }
	 } catch (PrinterException pe) {
	   System.err.println (pe);
	 }
       }
     }
   }

   class ExpListener implements ActionListener {
	     @Override
		public void actionPerformed(ActionEvent e) {
	       String q = queryToPrint;
	       ResultSet rSet;
	       q = "SELECT * FROM EDECMA WHERE numarc is NOT NULL" + q + " ORDER by numarc";
	       rSet = Jedecma.dbmgr.executeQuery(q);

	       String bn = "stat1";
			File f = new File(Uti1.getWrkDir() + bn + ".csv");

			while (f.exists()) {
				fileCnt++;
				f = new File(Uti1.getWrkDir() + bn + "-" + fileCnt + ".csv");
			}

			System.out.println("writing to " + f);

			FileWriter sw = null;
			try {
				sw = new FileWriter(f);
			} catch (IOException e1) {
				e1.printStackTrace();
			}

			CSVWriter writer = new CSVWriter(sw,';');

			try {
				ColumnNames cn = new ColumnNames();
				String[] entries = cn.getColNames(rSet);
				writer.writeNext(entries); // custom column header

				writer.writeAll(rSet, false); // no column header
				//writer.writeAll(rSet, true); // standard column header
				writer.close();

				Object[] options = { Jedecma.localMessagesBundle.getString("VIEW"), Jedecma.localMessagesBundle.getString("CANCEL") };
				int n = JOptionPane.showOptionDialog(
						null,
						Jedecma.localMessagesBundle.getString("EXPORT_EDECMA_MSG")
								+ ": " + f,
						Jedecma.localMessagesBundle.getString("EXPORT_EDECMA"),
						JOptionPane.WARNING_MESSAGE,
						JOptionPane.OK_CANCEL_OPTION,
						null,
		                options,
						options[1]
						);
				System.out.println("option dialog return value: " + n);
				switch (n) {
				case 0:
					if(Desktop.isDesktopSupported()){
						try{
							System.out.println("launching the associated application to open the file");
							Desktop.getDesktop().open(f); // opens file with spreadsheet
						} catch (Exception de) {
							System.out.println("unable to open file");
						}
					} else {
						System.out.println("unable to launch the associated application to open the file");
					}
					break;
				default:
					break;
				}

			} catch (IOException ex) {
				System.err.println(ex);
				Uti1.error("file IO error", true);
			} catch (SQLException ex) {
				System.err.println(ex);
				Uti1.error("SQL error", true);
			}


	     }
   }


 } // End Stat1 class


