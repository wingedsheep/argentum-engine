package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.arb.cards.KathariRemnant
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Kathari Remnant (Alara Reborn #23) — {2}{U}{B} Creature — Bird Skeleton 0/1.
 *
 * "Flying. {B}: Regenerate this creature. Cascade"
 */
class KathariRemnantScenarioTest : ScenarioTestBase() {

    init {
        test("{B}: a regeneration shield replaces its destruction") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardOnBattlefield(1, "Kathari Remnant")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val remnant = game.findPermanent("Kathari Remnant")!!

            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = remnant,
                    abilityId = KathariRemnant.activatedAbilities.single().id,
                )
            ).error shouldBe null
            game.resolveStack()

            game.castSpell(1, "Lightning Bolt", remnant).error shouldBe null
            game.resolveStack()

            withClue("regenerated: still on the battlefield, tapped") {
                game.isOnBattlefield("Kathari Remnant") shouldBe true
                game.state.getEntity(remnant)!!.has<TappedComponent>() shouldBe true
            }
        }

        test("casting it cascades into a cheaper spell") {
            val game = scenario()
                .withPlayers("Player1", "Player2")
                .withCardInHand(1, "Kathari Remnant")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInLibrary(1, "Grizzly Bears")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Kathari Remnant").error shouldBe null
            game.resolveStack() // cascade trigger exiles Grizzly Bears (MV 2 < 4) -> may cast
            game.getPendingDecision().shouldBeInstanceOf<YesNoDecision>()
            game.answerYesNo(true).error shouldBe null
            if (game.state.stack.isNotEmpty()) game.resolveStack()

            withClue("both the cascaded Grizzly Bears and the Remnant resolve") {
                game.isOnBattlefield("Grizzly Bears") shouldBe true
                game.isOnBattlefield("Kathari Remnant") shouldBe true
            }
        }
    }
}
