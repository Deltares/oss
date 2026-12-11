package nl.deltares.search.facet.checkbox;


import aQute.bnd.annotation.metatype.Meta;

@Meta.OCD(
        id = "nl.deltares.search.facet.checkbox.SwitchFacetConfiguration"
)
public interface SwitchFacetConfiguration {

    @Meta.AD(required = false, deflt = "", description = "Term field name of the articles to retrieve")
    String termFieldName();

    @Meta.AD(required = false, deflt = "true", description = "Term value of the articles to retrieve")
    String termValue();

    @Meta.AD(required = false, deflt = "true", description = "Is Term field part of a DDM Field array ")
    String isDdmField();

    @Meta.AD(required = false, deflt = "true", description = "Does the Term value contain wildcard")
    String useWildcard();

    @Meta.AD(required = false, deflt = "Facet title" , description = "Only for Term selection: Title of facet")
    String title();

    @Meta.AD(required = false, deflt = "", description = "Inline title with checkbox")
    String inlineTitle();

    @Meta.AD(required = false, deflt = "true", description = "Toggle visibility of facet portlet.")
    String visible();

}
