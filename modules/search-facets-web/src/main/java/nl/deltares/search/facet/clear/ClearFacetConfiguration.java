package nl.deltares.search.facet.clear;

import aQute.bnd.annotation.metatype.Meta;

@Meta.OCD(
        id = "nl.deltares.search.facet.clear.ClearFacetConfiguration"
)
public interface ClearFacetConfiguration {

    @Meta.AD(required = false, deflt = "Clear", description = "Provide button label")
    String caption();
}
