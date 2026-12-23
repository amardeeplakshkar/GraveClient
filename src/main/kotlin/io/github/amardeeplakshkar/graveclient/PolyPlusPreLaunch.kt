package io.github.amardeeplakshkar.graveclient

import io.github.amardeeplakshkar.graveclient.client.PolyPlusSentry
import io.github.amardeeplakshkar.graveclient.compat.ModConfigDefaults

//? if fabric || ornithe {
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint
//?}

class PolyPlusPreLaunch
//? if fabric || ornithe {
    : PreLaunchEntrypoint
//?}
{

    //? if fabric || ornithe {
    override
    //?}
    fun onPreLaunch() {
        PolyPlusSentry.markGameThread()
        PolyPlusSentry.initialize()
        ModConfigDefaults.apply()
    }

}
