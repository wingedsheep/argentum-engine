package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Ethersworn Shieldmage (Alara Reborn #4) — {1}{W}{U} Artifact Creature — Vedalken Wizard 2/2.
 *
 * "Flash. When this creature enters, prevent all damage that would be dealt to artifact
 * creatures this turn."
 */
class EtherswornShieldmageScenarioTest : ScenarioTestBase() {

    init {
        test("its entry shields every artifact creature this turn, but not other creatures") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Ethersworn Shieldmage")
                .withCardsInHand(1, "Lightning Bolt", 2)
                .withLandsOnBattlefield(1, "Plains", 1)
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Mountain", 3)
                .withCardOnBattlefield(2, "Ornithopter")
                .withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val ornithopter = game.findPermanent("Ornithopter")!!
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Ethersworn Shieldmage").error shouldBe null
            game.resolveStack() // the creature, then its enters trigger

            game.castSpell(1, "Lightning Bolt", ornithopter).error shouldBe null
            game.resolveStack()
            game.castSpell(1, "Lightning Bolt", bears).error shouldBe null
            game.resolveStack()

            withClue("the opponent's Ornithopter (an artifact creature) takes no damage") {
                game.isOnBattlefield("Ornithopter") shouldBe true
                (game.state.getEntity(ornithopter)!!.get<DamageComponent>()?.amount ?: 0) shouldBe 0
            }
            withClue("the non-artifact Grizzly Bears is not protected") {
                game.isInGraveyard(2, "Grizzly Bears") shouldBe true
            }
        }
    }
}
