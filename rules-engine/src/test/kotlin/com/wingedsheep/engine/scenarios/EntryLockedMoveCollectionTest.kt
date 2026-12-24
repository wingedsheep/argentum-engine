package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import io.kotest.matchers.shouldBe

/** A collection move records only the cards that reached the battlefield, for "if you do" and "that creature". */
class EntryLockedMoveCollectionTest : ScenarioTestBase() {
    init {
        test("a card barred from entering is not recorded as moved") {
            fun returned(vararg locks: String): Pair<Boolean, Int?> {
                var setup = scenario().withPlayers().withCardInGraveyard(1, "Grizzly Bears")
                for (lock in locks) setup = setup.withCardOnBattlefield(2, lock)
                val game = setup.build()
                val bears = game.findCardsInGraveyard(1, "Grizzly Bears").single()
                val result = EngineServices(cardRegistry).effectExecutorRegistry.execute(
                    game.state,
                    MoveCollectionEffect("cards", CardDestination.ToZone(Zone.BATTLEFIELD), storeMovedAs = "returned"),
                    EffectContext(
                        controllerId = game.player1Id, sourceId = null,
                        pipeline = PipelineState(storedCollections = mapOf("cards" to listOf(bears)))
                    )
                )
                return (bears in result.state.getBattlefield()) to result.updatedCollections["returned"]?.size
            }
            returned() shouldBe (true to 1)
            returned("Grafdigger's Cage") shouldBe (false to 0)
        }
    }
}
