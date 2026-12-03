package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Gore Vassal (MBS #7) — "Sacrifice this creature: Put a -1/-1 counter on target creature. Then if
 * that creature's toughness is 1 or greater, regenerate it."
 *
 * The toughness check is read at resolution, after the counter is placed.
 */
class GoreVassalScenarioTest : ScenarioTestBase() {
    init {
        val abilityId = cardRegistry.getCard("Gore Vassal")!!.script.activatedAbilities.single().id

        test("a creature left with toughness 1 or more gets the counter and a regeneration shield") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Gore Vassal")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardInHand(1, "Lightning Bolt")
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val vassal = game.findPermanent("Gore Vassal")!!
            val giant = game.findPermanent("Hill Giant")!!

            game.execute(
                ActivateAbility(game.player1Id, vassal, abilityId, listOf(ChosenTarget.Permanent(giant)))
            ).error shouldBe null
            withClue("Gore Vassal is sacrificed as a cost") { game.isInGraveyard(1, "Gore Vassal") shouldBe true }
            game.resolveStack()

            withClue("Hill Giant has a -1/-1 counter and is now 2/2") {
                game.state.getEntity(giant)!!.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
                game.state.projectedState.getToughness(giant) shouldBe 2
            }

            game.castSpell(1, "Lightning Bolt", giant).error shouldBe null
            game.resolveStack()
            withClue("the regeneration shield saves the Giant from lethal Bolt damage") {
                game.isOnBattlefield("Hill Giant") shouldBe true
            }
        }

        test("a creature the counter brings to 0 toughness dies") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Gore Vassal")
                .withCardOnBattlefield(2, "Memnite")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val vassal = game.findPermanent("Gore Vassal")!!
            val memnite = game.findPermanent("Memnite")!!

            game.execute(
                ActivateAbility(game.player1Id, vassal, abilityId, listOf(ChosenTarget.Permanent(memnite)))
            ).error shouldBe null
            game.resolveStack()

            withClue("Memnite is 0/0 and dies to the state-based action") {
                game.isInGraveyard(2, "Memnite") shouldBe true
            }
        }
    }
}
