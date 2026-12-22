<div class="main-navbar not-prose ">
    <div class="nav-menu">
        <nav class="sort-pages modify-pages" role="navigation" style="touch-action: none;">
            <ol class="flex flex-row items-center" role="menubar">
                <#if entries?has_content>
                    <#list entries as nav_item>
                        <#assign
                        nav_item_attr_has_popup = ""
                        nav_item_attr_selected = ""
                        nav_item_css_class = ""
                        nav_item_layout = nav_item.getLayout()
                        />

                        <#if nav_item.isSelected()>
                            <#assign
                            nav_item_attr_has_popup = "aria-haspopup='true'"
                            nav_item_attr_selected = "aria-selected='true'"
                            nav_item_css_class = "selected"
                            />
                        </#if>

                        <li ${nav_item_attr_selected} class="${nav_item_css_class} mx-4 last:ml-4" id="layout_${nav_item.getLayoutId()}" role="presentation">

                            <a class="group relative block text-lg font-medium" aria-labelledby="layout_${nav_item.getLayoutId()}" ${nav_item_attr_has_popup} href="${nav_item.getURL()}" ${nav_item.getTarget()} role="menuitem">
                                <span class="block"> ${nav_item.getName()}</span>
                                <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 32 32" aria-hidden="false" role="img" class="absolute top-0 left-0 mt-9 ml-[50%] w-2 h-2 text-app-green--caribbean -translate-x-1/2 transition duration-150 opacity-0"><circle fill="currentColor" cx="16" cy="16" r="15"></circle></svg>
                            </a>
                        </li>
                    </#list>
                </#if>
            </ol>
        </nav>
    </div>
</div>