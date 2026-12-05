package nl.markmaaktmedia.drip.island

import nl.markmaaktmedia.drip.data.ShownKind
import nl.markmaaktmedia.drip.data.ShownKind.CALL
import nl.markmaaktmedia.drip.data.ShownKind.CHARGING
import nl.markmaaktmedia.drip.data.ShownKind.LIVE
import nl.markmaaktmedia.drip.data.ShownKind.MUSIC
import nl.markmaaktmedia.drip.data.ShownKind.NAVIGATION
import nl.markmaaktmedia.drip.data.ShownKind.PRIVACY
import nl.markmaaktmedia.drip.data.ShownKind.TORCH
import org.junit.Assert.assertEquals
import org.junit.Test

class ShownOrderTest {
    private val torch = IslandContent.Torch(TorchInfo(available = true, on = true))
    private val camera = IslandContent.Privacy(PrivacyInfo(camera = true))
    private val charging = IslandContent.Charging(BatteryInfo(charging = true))

    @Test fun nothingSavedIsTheOrderItAlwaysHad() {
        assertEquals(listOf(CALL, NAVIGATION, LIVE, MUSIC, PRIVACY, TORCH, CHARGING), ShownKind.parse(null))
        assertEquals(ShownKind.DEFAULT_ORDER, ShownKind.parse(""))
    }

    @Test fun aSavedOrderComesBackAsItWas() {
        val order = listOf(MUSIC, NAVIGATION, CALL, TORCH, LIVE, CHARGING, PRIVACY)
        assertEquals(order, ShownKind.parse(ShownKind.format(order)))
    }

    @Test fun unknownNamesAndRepeatsAreLeftOut() {
        assertEquals(
            listOf(MUSIC, CALL, NAVIGATION, LIVE, PRIVACY, TORCH, CHARGING),
            ShownKind.parse("MUSIC,WEATHER,CALL,MUSIC,NAVIGATION,LIVE,PRIVACY,TORCH,CHARGING"),
        )
    }

    @Test fun aKindTheSavedOrderDidNotKnowJoinsAfterItsDefaultNeighbour() {
        // Saved before navigation had a place of its own: it comes right after calls, as by default.
        assertEquals(listOf(MUSIC, CALL, NAVIGATION, LIVE, PRIVACY, TORCH, CHARGING), ShownKind.parse("MUSIC,CALL,LIVE,PRIVACY,TORCH,CHARGING"))
        // A first kind missing goes to the front.
        assertEquals(CALL, ShownKind.parse("NAVIGATION,LIVE,MUSIC,PRIVACY,TORCH,CHARGING").first())
    }

    @Test fun whatIsGoingOnFollowsTheChosenOrder() {
        val going = mapOf(TORCH to listOf(torch), PRIVACY to listOf(camera), CHARGING to listOf(charging))
        assertEquals(listOf(camera, torch, charging), inShownOrder(ShownKind.DEFAULT_ORDER, going, ringing = false))
        assertEquals(
            listOf(charging, torch, camera),
            inShownOrder(listOf(CHARGING, TORCH, MUSIC, PRIVACY, CALL, NAVIGATION, LIVE), going, ringing = false),
        )
    }

    @Test fun aRingingCallComesFirstWhateverTheOrder() {
        val call = IslandContent.Torch(TorchInfo(available = true, on = true, strength = 2))
        val going = mapOf(CALL to listOf(call), TORCH to listOf(torch))
        val order = listOf(TORCH, MUSIC, CALL, NAVIGATION, LIVE, PRIVACY, CHARGING)
        assertEquals(listOf(torch, call), inShownOrder(order, going, ringing = false))
        assertEquals(listOf(call, torch), inShownOrder(order, going, ringing = true))
    }
}
