package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.continuations.entityIdToChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Veilstone Amulet — {3} Artifact (FUT #166).
 *
 * "Whenever you cast a spell, creatures you control can't be the targets of spells or abilities
 * your opponents control this turn."
 *
 * The trigger grants its controller a turn-long rule rather than giving the creatures an ability,
 * so it also covers a creature that enters afterwards, it binds only the opponents, and it ends
 * with the turn.
 */
class VeilstoneAmuletScenarioTest : ScenarioTestBase() {

    /** Player 1 (active) has the Amulet and a Grizzly Bears; player 2 holds Shock and a Prodigal Sorcerer. */
    private fun game(): TestGame = scenario()
        .withPlayers("Amulet", "Opponent")
        .withCardOnBattlefield(1, "Veilstone Amulet")
        .withCardOnBattlefield(1, "Grizzly Bears")
        .withCardInHand(1, "Llanowar Elves")
        .withCardInHand(1, "Shock")
        .withLandsOnBattlefield(1, "Forest", 1)
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardInHand(2, "Shock")
        .withLandsOnBattlefield(2, "Mountain", 1)
        .withCardOnBattlefield(2, "Prodigal Sorcerer")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(1, "Forest")
        .withCardInLibrary(2, "Mountain")
        .withCardInLibrary(2, "Mountain")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    /** Player 1 casts Llanowar Elves; the Amulet's trigger and the Elves resolve. */
    private fun TestGame.castElves() {
        castSpell(1, "Llanowar Elves").error shouldBe null
        resolveStack()
    }

    private fun TestGame.pingWithSorcerer(targetId: com.wingedsheep.sdk.model.EntityId) =
        execute(
            ActivateAbility(
                playerId = player2Id,
                sourceId = findPermanent("Prodigal Sorcerer")!!,
                abilityId = cardRegistry.getCard("Prodigal Sorcerer")!!.script.activatedAbilities[0].id,
                targets = listOf(entityIdToChosenTarget(state, targetId))
            )
        )

    init {
        test("before you cast a spell, the opponent may target your creatures") {
            val game = game()
            game.passPriority()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(2, "Shock", bears).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }

        test("after you cast a spell, opponents' spells and abilities can't target your creatures — including one that entered afterwards") {
            val game = game()
            game.castElves()
            game.passPriority()
            val bears = game.findPermanent("Grizzly Bears")!!
            val elves = game.findPermanent("Llanowar Elves").shouldNotBeNull()

            withClue("the opponent's Shock can't target the Bears") {
                game.castSpell(2, "Shock", bears).error shouldNotBe null
            }
            withClue("nor the Elves, which entered after the trigger resolved") {
                game.castSpell(2, "Shock", elves).error shouldNotBe null
            }
            withClue("the opponent's activated ability can't target them either") {
                game.pingWithSorcerer(bears).error shouldNotBe null
                game.pingWithSorcerer(elves).error shouldNotBe null
            }
            game.isOnBattlefield("Grizzly Bears") shouldBe true
            game.isOnBattlefield("Llanowar Elves") shouldBe true
        }

        test("your own spells may still target your creatures") {
            val game = game()
            game.castElves()
            val bears = game.findPermanent("Grizzly Bears")!!

            game.castSpell(1, "Shock", bears).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }

        test("the protection ends with the turn") {
            val game = game()
            game.castElves()
            game.passPriority()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(2, "Shock", bears).error shouldNotBe null

            game.passUntilPhase(Phase.ENDING, Step.END)
            game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            withClue("on the opponent's turn the Bears are fair game again") {
                game.state.activePlayerId shouldBe game.player2Id
                game.castSpell(2, "Shock", bears).error shouldBe null
            }
            game.resolveStack()
            game.isOnBattlefield("Grizzly Bears") shouldBe false
        }
    }
}
