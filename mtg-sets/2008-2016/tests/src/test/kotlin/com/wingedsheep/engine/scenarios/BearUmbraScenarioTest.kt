package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Bear Umbra (ROE #177) — the Aura grants "Whenever this creature attacks, untap all lands you
 * control" to the enchanted creature. Pins that the granted trigger fires on attack, untaps only
 * the attacking side's lands, and that "you" is the enchanted creature's controller when the Aura
 * sits on someone else's creature.
 */
class BearUmbraScenarioTest : ScenarioTestBase() {
    init {
        test("attacking untaps all lands you control and leaves the opponent's lands tapped") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Grizzly Bears", summoningSickness = false)
                .withCardAttachedTo(1, "Bear Umbra", "Grizzly Bears")
                .withCardOnBattlefield(1, "Forest", tapped = true)
                .withCardOnBattlefield(1, "Forest", tapped = true)
                .withCardOnBattlefield(2, "Mountain", tapped = true)
                .withActivePlayer(1)
                .inPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                .build()

            val bears = game.findPermanent("Grizzly Bears")!!
            withClue("enchanted creature gets +2/+2") {
                game.state.projectedState.getPower(bears) shouldBe 4
                game.state.projectedState.getToughness(bears) shouldBe 4
            }

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 2)).error shouldBe null
            game.resolveStack()

            withClue("the attacking player's Forests untap") {
                game.findPermanents("Forest").forEach {
                    game.state.getEntity(it)!!.has<TappedComponent>() shouldBe false
                }
            }
            withClue("the opponent's Mountain stays tapped") {
                game.state.getEntity(game.findPermanent("Mountain")!!)!!.has<TappedComponent>() shouldBe true
            }
        }

        test("on an opponent's creature the lands untapped are that creature's controller's") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(2, "Grizzly Bears", summoningSickness = false)
                .withCardAttachedTo(1, "Bear Umbra", "Grizzly Bears")
                .withCardOnBattlefield(1, "Forest", tapped = true)
                .withCardOnBattlefield(2, "Mountain", tapped = true)
                .withActivePlayer(2)
                .inPhase(Phase.COMBAT, Step.BEGIN_COMBAT)
                .build()

            game.advanceToPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Grizzly Bears" to 1)).error shouldBe null
            game.resolveStack()

            withClue("the granted trigger is controlled by the enchanted creature's controller") {
                game.state.getEntity(game.findPermanent("Mountain")!!)!!.has<TappedComponent>() shouldBe false
                game.state.getEntity(game.findPermanent("Forest")!!)!!.has<TappedComponent>() shouldBe true
            }
        }
    }
}
