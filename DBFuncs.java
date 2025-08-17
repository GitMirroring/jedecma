/*
 * DBFuncs.java - simple DB functions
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

import java.time.LocalDate;
import java.time.Period;

public final class DBFuncs {

	public static double maxdim( String ds ) {
		/*
		 * returns max of numbers in string like "10X25X20" (tumor dimensions)
		 */
		double dmax, wn;
		ds = ds.trim().toUpperCase();
		wn = 0;
		dmax = 0;
		String ws = "";
		int dtrail = 1;

	    for ( int i = 0; i < ds.length(); i++) {
	        String c = ds.substring(i, i+1);

	        if ( c.equals(",")) { // comma to dec.point
	        	c = ".";
	        }

	        String chrs = " .0123456789X"; // allowed chrs, other converted to "X"

			if ( chrs.indexOf(c) > -1 ) {
	        	ws += c;
	        	dtrail = 0;
	        } else {
	        	if ( dtrail == 0 ) {
	            	ws += "X";
	        	}
	        }
	    }
	    ds = ws;

		while (ds.length() > 0) {
			int p = ds.indexOf("X");
			if (p > -1) {
				ws = ds.substring(0,p).trim();
				ds = ds.substring(p+1).trim();
			} else {
				ws = ds;
				ds = "";
			}
			try {
				wn = Double.parseDouble(ws);
			} catch (Exception e) {
				wn = 0;
			}
			if ( wn > dmax ) {
				dmax = wn;
			}
		}
		return dmax;
	}

	public static int ageEx(String bd, String ed ) {
		/*
		 * returns age given birth and date (Java 1.8 required)
		 */
		try {
		  LocalDate birthDate = LocalDate.parse(bd);
		  LocalDate examDate = LocalDate.parse(ed);
		  if ((birthDate != null) && (examDate != null)) {
			return Period.between(birthDate, examDate).getYears();
		  } else {
			return 0;
		  }
	    } catch (Exception e) {
		  return 0;
	    }

	}
}
