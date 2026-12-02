package org.goonclient.goonplus

import org.goonclient.goonplus.client.GoonPlusSentry
import org.goonclient.goonplus.compat.ModConfigDefaults

//? if fabric || ornithe {
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
//?}

class GoonPlusPreLaunch
//? if fabric || ornithe {
    : PreLaunchEntrypoint
//?}
{

    //? if fabric || ornithe {
    override
    //?}
    fun onPreLaunch() {
        GoonPlusSentry.markGameThread()
        GoonPlusSentry.initialize()
        ModConfigDefaults.apply()
    }

}
