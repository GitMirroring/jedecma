/*
 * ColumnNames.java - define column names for export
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

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

public class ColumnNames {

	   HashMap<String, String> map;

	   public ColumnNames() {
		   // DB columnName To keyword used in property
		   map = new HashMap<>();
		   map.put("DGNECO", "ECO_DIAG");
		   map.put("NUMARC", "EXAM_NR");
		   map.put("DGNIST", "IST_DIAG");
		   map.put("DGNCIT", "CIT_DIAG");
		   map.put("ISTECO", "ECODGN_EQ_ISTECO");
		   map.put("COGNOM", "NAME");
		   map.put("DATESA", "EXAM_DATE");
		   map.put("DATNAS", "BIRTH_DATE");
		   map.put("TMMALG", "PER_MALIGN");
		   map.put("FAMPAT", "FAM_PATHOL");
		   map.put("PESOPZ", "WEIGHT");
		   map.put("ALTZPZ", "HEIGHT");
		   map.put("NMRFGL", "NR_CHILDREN");
		   map.put("ALLATT", "SUCKLE");
		   map.put("MENARC", "AGE_MENARCHE");
		   map.put("MSTRZN", "MENSTR");
		   map.put("DATUMS", "DATE_LST_CYCLE");
		   map.put("MENOPA", "MENOP");
		   map.put("DTMAMM", "MAMM_DATE");
		   map.put("ESMAMM", "MAMM_RES");
		   map.put("DTLECO", "ECGR_DATE");
		   map.put("RELECO", "ECGR_RES");
		   map.put("DTLMRI", "MRES_DATE");
		   map.put("RELMRI", "MRES_RES");
		   map.put("CITECO", "ECODGN_EQ_CITECO");
		   map.put("SPSGHI", "GLND_THICK_1");
		   map.put("SPSGH1", "GLND_THICK_2");
		   map.put("EGMAMM", "MAM_ECOGEN");
		   map.put("TCAPEZ", "NIPPLES");
		   map.put("MASTOD", "MASTODYNIA");
		   map.put("TDOTTI", "DUCTS");
		   map.put("PROLID", "PROLID");
		   map.put("MPFBCS", "MASTOP_FICY");
		   map.put("MPMICS", "MASTOP_MICY");
		   map.put("MPMACS", "MASTOP_MACY");
		   map.put("TESCRC", "SECRETION");
		   map.put("EMATIC", "HEMATIC");
		   map.put("FIBNOD", "NODULAR_FIBR");
		   map.put("VGENCS", "ENDOC_PROL");
		   map.put("ESMICA", "MICROCAL");
		   map.put("ARPROL", "PROL_AREA");
		   map.put("ESMACA", "MACROCAL");
		   map.put("TMCOMP", "ONSET_AGE");
		   map.put("DISCUT", "DIST_SKIN");
		   map.put("DISFAS", "DIST_BAND");
		   map.put("DISCAP", "DIST_NIPP");
		   map.put("TMSUPE", "DIMENS");
		   map.put("TMSUPE", "SURFACE");
		   map.put("TMVOLU", "VOLUME");
		   map.put("TMCONT", "CONTOURS");
		   map.put("TMMARG", "MARGINS");
		   map.put("TMEGEN", "TUM_ECOGEN");
		   map.put("TMATTN", "ATTENUAT");
		   map.put("TMCONO", "SHADOW_CONE");
		   map.put("TMTUNN", "TUNNEL");
		   map.put("TMMACA", "MACROCAL");
		   map.put("TMMICA", "MICROCAL");
		   map.put("TMTMAC", "MACROC_TYPE");
		   map.put("TMTMIC", "MICROC_TYPE");
		   map.put("TMCOOP", "COOPER");
		   map.put("TMEGCU", "SKIN_ECOGEN");
		   map.put("TMSASC", "UB_ADIP_LAYER");
		   map.put("TMSARM", "RB_ADIP_LAYER");
		   map.put("TMEGFM", "MUSC_ECOGEN");
		   map.put("TMINFA", "MUSC_INFILT");
		   map.put("TMDOPP", "DOPPLER");
		   map.put("TSTTUM", "TUM_PRESENT");
		   map.put("DTLELG", "ELGR_DATE");
		   map.put("RELELG", "ELGR_RES");
		   map.put("DTLFNA", "FNAB_DATE");
		   map.put("RELFNA", "FNAB_RES");
		   map.put("DTLBIO", "CBIO_DATE");
		   map.put("RELBIO", "CBIO_RES");
		   map.put("TERMED", "MEDIC_TH");
		   map.put("TERCHI", "LAST_SURG_TH");
		   map.put("TMSEDE", "SITE");
		   map.put("TMDIME", "DIMENS");
		   map.put("TAPRGH", "PREGL_ADIP_TISS");
		   map.put("TAREGH", "RETROMAM_ADIP_TISS");
		   map.put("TAINGH", "INTRAGL_ADIP_TISS");
		   map.put("DRMAMM", "MAMM_PHD");
		   map.put("ECBPRV", "PROV");
		   map.put("MASTSE", "MASTODYNIA_SITE");
		   map.put("OPLECO", "ECGR_PHD");
		   map.put("OPLMRI", "MRES_PHD");
		   map.put("OPLELG", "ELGR_PHD");
		   map.put("OPLFNA", "FNAB_PHD");
		   map.put("OPLBIO", "CBIO_PHD");
	   }

	   public String[] getColNames(ResultSet rs) {
		   ArrayList<String> names = new ArrayList<>();
		   String name;
		   try {
		     ResultSetMetaData columns = rs.getMetaData();
	          int i = 1;
	          int n = columns.getColumnCount();
	          while (i <= n) {
	        	name = map(columns.getColumnName(i));
	            i++;
	            names.add(name);
	          }
		   } catch (SQLException ex) {
				System.err.println(ex);
		   }
	       String[] entries = names.toArray(new String[names.size()]);
		   return entries;
	   }

	private String map(String name) {
		// converts name to description as in properties

		String k;
		k = map.get(name); // 1st: converts name to keyword; if not found, returns null

		String m;
		if ( k != null ) {
		  // 2nd: converts keyword to description
		  try {
			m = Jedecma.localMessagesBundle.getString(k);
		  } catch (Exception e) {
			m = name;
		  }
		} else {
			m = name;
		}
		return m.replace(';', ' ');
	}

} // end ColumnNames class


