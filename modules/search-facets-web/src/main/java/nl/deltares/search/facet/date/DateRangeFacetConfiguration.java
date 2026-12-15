package nl.deltares.search.facet.date;

import aQute.bnd.annotation.metatype.Meta;

@Meta.OCD(
        id = "nl.deltares.search.facet.date.DateRangeFacetConfiguration"
)
public interface DateRangeFacetConfiguration {

    @Meta.AD(required = false)
    String startDate();

    @Meta.AD(required = false)
    String endDate();

    @Meta.AD(required = false)
    String setStartNow();

    @Meta.AD(required = false, deflt = "false", description = "Enable dark mode for the facet")
    String darkModus();

    @Meta.AD(required = false, deflt = "Date Range" , description = "Title of facet")
    String title();

    @Meta.AD(required = false, deflt = "registrationDate", description = "Term field name of the articles to retrieve")
    String termFieldName();

}
