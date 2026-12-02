package org.goonclient.goonconfig.api.ui.v1.page

import org.goonclient.goonconfig.api.ui.v1.ExperimentalGoonConfigUiApi

@ExperimentalGoonConfigUiApi
public class PageGroup internal constructor(public val id: String, public val title: PageText, public val order: Int) {
    override fun equals(other: Any?): Boolean = this === other || (other is PageGroup && other.id == id)

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "PageGroup(id=$id, order=$order)"

    public companion object {
        @JvmField
        public val MODS_AND_OPTIONS: PageGroup =
            PageGroup("goonconfig:mods_and_options", PageText.translatable("goonconfig.pagegroup.mods_and_options", "Mods & Options"), 100)

        @JvmField
        public val PERSONALIZATION: PageGroup =
            PageGroup("goonconfig:personalization", PageText.translatable("goonconfig.pagegroup.personalization", "Personalization"), 200)

        @JvmField
        public val GOONCONFIG: PageGroup =
            PageGroup("goonconfig:goonconfig", PageText.translatable("goonconfig.pagegroup.goonconfig", "Goon Config"), 300)

        @JvmStatic
        public fun create(id: String, title: PageText, order: Int): PageGroup {
            GoonConfigPages.requireNamespacedId(id)
            return PageGroup(id, title, order)
        }
    }
}
