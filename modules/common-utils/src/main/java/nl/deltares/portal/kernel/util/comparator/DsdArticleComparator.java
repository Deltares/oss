package nl.deltares.portal.kernel.util.comparator;

import com.liferay.portal.kernel.util.OrderByComparator;
import nl.deltares.portal.model.DsdArticle;
import nl.deltares.portal.model.impl.Download;
import nl.deltares.portal.model.impl.Event;
import nl.deltares.portal.model.impl.Registration;

import java.util.Comparator;

public class DsdArticleComparator extends OrderByComparator<DsdArticle> implements Comparator<DsdArticle> {

    @Override
    public int compare(DsdArticle dsdo1, DsdArticle dsdo2) {

        if (dsdo1 == null) {
            return dsdo2 == null ? 0 : -1;
        }
        if (dsdo2 == null) {
            return 1;
        }

        if (dsdo1 instanceof Registration && dsdo2 instanceof Registration) {
            java.util.Date startTime1 = ((Registration) dsdo1).getStartTime();
            java.util.Date startTime2 = ((Registration) dsdo2).getStartTime();
            if (startTime1 == null) {
                return startTime2 == null ? 0 : 1;
            }
            if (startTime2 == null) {
                return -1;
            }
            return startTime1.compareTo(startTime2);
        } else if (dsdo1 instanceof Event && dsdo2 instanceof Event) {
            java.util.Date startTime1 = ((Event) dsdo1).getStartTime();
            java.util.Date startTime2 = ((Event) dsdo2).getStartTime();
            if (startTime1 == null) {
                return startTime2 == null ? 0 : 1;
            }
            if (startTime2 == null) {
                return -1;
            }
            return startTime1.compareTo(startTime2);
        } else if (dsdo1 instanceof Download && dsdo2 instanceof Download) {
            String fileName1 = ((Download) dsdo1).getFileName();
            String fileName2 = ((Download) dsdo2).getFileName();
            if (fileName1 == null) {
                return fileName2 == null ? 0 : 1;
            }
            if (fileName2 == null) {
                return -1;
            }
            return fileName1.compareTo(fileName2);
        }
//reverse order
        String title1 = dsdo1.getTitle();
        String title2 = dsdo2.getTitle();
        if (title1 == null) {
            return title2 == null ? 0 : 1;
        }
        if (title2 == null) {
            return -1;
        }
        return title1.compareTo(title2);
    }


}
