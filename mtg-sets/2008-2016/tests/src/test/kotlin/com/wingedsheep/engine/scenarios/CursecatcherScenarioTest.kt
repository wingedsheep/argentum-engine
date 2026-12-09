package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.shm.cards.Cursecatcher
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Cursecatcher (SHM #34) — {U} Creature — Merfolk Wizard 1/1.
 * "Sacrifice this creature: Counter target instant or sorcery spell unless its controller pays {1}."
 */
class CursecatcherScenarioTest : ScenarioTestBase() {

    private val abilityId = Cursecatcher.activatedAbilities.first().id

    init {
        /** Player 2 casts [spell] with [islands] Islands; Player 1 then holds priority with Cursecatcher out. */
        fun spellOnStack(spell: String, islands: Int): TestGame {
            var builder = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Cursecatcher")
                .withCardInHand(2, spell)
                .withLandsOnBattlefield(2, "Island", islands)
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            repeat(5) { builder = builder.withCardInLibrary(2, "Grizzly Bears") }
            val game = builder.build()
            game.castSpell(2, spell).error shouldBe null
            game.passPriority()
            return game
        }

        fun TestGame.activateOn(spellName: String) = execute(
            ActivateAbility(
                playerId = player1Id,
                sourceId = findPermanent("Cursecatcher")!!,
                abilityId = abilityId,
                targets = listOf(
                    ChosenTarget.Spell(state.stack.first { state.getEntity(it)?.get<CardComponent>()?.name == spellName })
                ),
            )
        )

        test("sacrificed, it counters a sorcery whose controller can't pay {1}") {
            val game = spellOnStack("Divination", islands = 3)

            game.activateOn("Divination").error shouldBe null
            withClue("Cursecatcher is sacrificed as the cost") {
                game.isInGraveyard(1, "Cursecatcher") shouldBe true
            }
            game.resolveStack()
            if (game.getPendingDecision() is YesNoDecision) game.answerYesNo(false)
            game.resolveStack()

            game.isInGraveyard(2, "Divination") shouldBe true
            withClue("Divination was countered, so no cards were drawn") {
                game.handSize(2) shouldBe 0
            }
        }

        test("the spell resolves when its controller pays {1}") {
            val game = spellOnStack("Divination", islands = 4)

            game.activateOn("Divination").error shouldBe null
            game.resolveStack()
            (game.getPendingDecision() is YesNoDecision) shouldBe true
            game.answerYesNo(true)
            if (game.getPendingDecision() is SelectManaSourcesDecision) game.submitManaSourcesAutoPay()
            game.resolveStack()

            game.handSize(2) shouldBe 2
        }

        test("a creature spell is not a legal target") {
            val game = spellOnStack("Coral Merfolk", islands = 2)

            game.activateOn("Coral Merfolk").error shouldNotBe null
            game.isOnBattlefield("Cursecatcher") shouldBe true
        }
    }
}
