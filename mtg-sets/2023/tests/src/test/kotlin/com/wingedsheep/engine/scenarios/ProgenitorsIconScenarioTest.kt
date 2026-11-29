package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Progenitor's Icon (LCC #100) — "As this artifact enters, choose a creature type. {T}: The next
 * spell of the chosen type you cast this turn can be cast as though it had flash."
 *
 * Played in the controller's upkeep, where a creature spell normally can't be cast. Pins that the
 * grant covers only the chosen type, is spent by the first matching spell, survives the Icon
 * leaving the battlefield (the type is bound as the ability resolves), and that an Icon with no
 * chosen type grants nothing (2023-11-10 ruling).
 */
class ProgenitorsIconScenarioTest : ScenarioTestBase() {

    private val flashAbilityId by lazy { cardRegistry.getCard("Progenitor's Icon")!!.activatedAbilities[1].id }

    private fun newGame(chosenType: String? = "Bear"): TestGame {
        val game = scenario()
            .withPlayers("Alice", "Bob")
            .withCardOnBattlefield(1, "Progenitor's Icon")
            .withCardInHand(1, "Grizzly Bears")
            .withCardInHand(1, "Grizzly Bears")
            .withCardInHand(1, "Hill Giant")
            .withCardInHand(1, "Shatter")
            .withLandsOnBattlefield(1, "Forest", 4)
            .withLandsOnBattlefield(1, "Mountain", 4)
            .withCardInLibrary(1, "Forest")
            .withCardInLibrary(2, "Forest")
            .withActivePlayer(1)
            .withPriorityPlayer(1)
            .inPhase(Phase.BEGINNING, Step.UPKEEP)
            .build()
        if (chosenType != null) {
            val icon = game.findPermanent("Progenitor's Icon")!!
            game.state = game.state.updateEntity(icon) { c ->
                c.with(CastChoicesComponent(chosen = mapOf(ChoiceSlot.CREATURE_TYPE to ChoiceValue.TextChoice(chosenType))))
            }
        }
        return game
    }

    private fun TestGame.activateIcon() {
        execute(
            ActivateAbility(playerId = player1Id, sourceId = findPermanent("Progenitor's Icon")!!, abilityId = flashAbilityId)
        ).error shouldBe null
        resolveStack()
    }

    init {
        context("Progenitor's Icon") {
            test("without activating it, a creature of the chosen type can't be cast in upkeep") {
                val game = newGame()
                game.castSpell(1, "Grizzly Bears").error shouldNotBe null
            }

            test("the next spell of the chosen type can be cast as though it had flash, once") {
                val game = newGame()
                game.activateIcon()

                withClue("a creature of another type gets no flash") {
                    game.castSpell(1, "Hill Giant").error shouldNotBe null
                }
                game.castSpell(1, "Grizzly Bears").error shouldBe null
                game.resolveStack()
                game.isOnBattlefield("Grizzly Bears") shouldBe true

                withClue("the grant covered only the next spell of that type") {
                    game.castSpell(1, "Grizzly Bears").error shouldNotBe null
                }
            }

            test("the grant keeps working after the Icon leaves the battlefield") {
                val game = newGame()
                game.activateIcon()
                game.castSpell(1, "Shatter", game.findPermanent("Progenitor's Icon")!!).error shouldBe null
                game.resolveStack()
                game.isOnBattlefield("Progenitor's Icon") shouldBe false

                game.castSpell(1, "Grizzly Bears").error shouldBe null
            }

            test("with no chosen type, the ability does nothing") {
                val game = newGame(chosenType = null)
                game.activateIcon()
                game.castSpell(1, "Grizzly Bears").error shouldNotBe null
            }
        }
    }
}
