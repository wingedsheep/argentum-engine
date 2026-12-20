package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/** Ghostflame Sliver — All Slivers are colorless. */
class GhostflameSliverScenarioTest : ScenarioTestBase() {
    init {
        fun board() = scenario()
            .withPlayers("First", "Second")
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

        fun TestGame.colorsOf(id: EntityId): Set<Color> = state.projectedState.colorSetOf(id)
        fun TestGame.colors(name: String): Set<Color> = colorsOf(findPermanent(name)!!)

        test("every player's Sliver permanents are colorless, but Sliver spells and cards keep their colors") {
            val game = board()
                .withCardInHand(1, "Ghostflame Sliver")
                .withCardInHand(1, "Muscle Sliver")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withLandsOnBattlefield(1, "Forest", 2)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Winged Sliver")
                .build()
            val ghostflame = game.findCardsInHand(1, "Ghostflame Sliver").single()
            val muscle = game.findCardsInHand(1, "Muscle Sliver").single()

            game.castSpell(1, "Ghostflame Sliver").error shouldBe null
            withClue("Ghostflame Sliver as a spell") { game.colorsOf(ghostflame) shouldBe setOf(Color.BLACK, Color.RED) }
            game.colors("Winged Sliver") shouldBe setOf(Color.BLUE)
            game.resolveStack()

            game.colors("Ghostflame Sliver") shouldBe emptySet()
            game.colors("Winged Sliver") shouldBe emptySet()
            game.colors("Grizzly Bears") shouldBe setOf(Color.GREEN)

            withClue("Muscle Sliver in hand") { game.colorsOf(muscle) shouldBe setOf(Color.GREEN) }
            game.castSpell(1, "Muscle Sliver").error shouldBe null
            withClue("Muscle Sliver as a spell") { game.colorsOf(muscle) shouldBe setOf(Color.GREEN) }
            game.resolveStack()
            game.colors("Muscle Sliver") shouldBe emptySet()
        }

        test("a later color change wins, an earlier one is overridden") {
            val later = board()
                .withCardOnBattlefield(1, "Ghostflame Sliver")
                .withCardOnBattlefield(1, "Muscle Sliver")
                .withCardInHand(1, "Thoughtlace")
                .withLandsOnBattlefield(1, "Island", 1)
                .build()
            later.castSpell(1, "Thoughtlace", later.findPermanent("Muscle Sliver")!!).error shouldBe null
            later.resolveStack()
            later.colors("Muscle Sliver") shouldBe setOf(Color.BLUE)
            later.colors("Ghostflame Sliver") shouldBe emptySet()

            val earlier = board()
                .withCardOnBattlefield(1, "Muscle Sliver")
                .withCardInHand(1, "Thoughtlace")
                .withCardInHand(1, "Ghostflame Sliver")
                .withLandsOnBattlefield(1, "Island", 1)
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .build()
            earlier.castSpell(1, "Thoughtlace", earlier.findPermanent("Muscle Sliver")!!).error shouldBe null
            earlier.resolveStack()
            earlier.colors("Muscle Sliver") shouldBe setOf(Color.BLUE)
            earlier.castSpell(1, "Ghostflame Sliver").error shouldBe null
            earlier.resolveStack()
            earlier.colors("Muscle Sliver") shouldBe emptySet()
        }

        test("once it is no longer a Sliver it regains its colors and still makes other Slivers colorless") {
            val game = board()
                .withCardOnBattlefield(1, "Ghostflame Sliver")
                .withCardOnBattlefield(1, "Muscle Sliver")
                .withCardOnBattlefield(1, "Amoeboid Changeling")
                .build()
            withClue("a changeling is a Sliver") { game.colors("Amoeboid Changeling") shouldBe emptySet() }

            val loseAllCreatureTypes = cardRegistry.getCard("Amoeboid Changeling")!!.activatedAbilities[1].id
            game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = game.findPermanent("Amoeboid Changeling")!!,
                    abilityId = loseAllCreatureTypes,
                    targets = listOf(ChosenTarget.Permanent(game.findPermanent("Ghostflame Sliver")!!))
                )
            ).error shouldBe null
            game.resolveStack()

            game.colors("Ghostflame Sliver") shouldBe setOf(Color.BLACK, Color.RED)
            game.colors("Muscle Sliver") shouldBe emptySet()
        }
    }
}
