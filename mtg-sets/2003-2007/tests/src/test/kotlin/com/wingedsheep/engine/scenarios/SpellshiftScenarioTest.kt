package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Spellshift (PLC #47) — counter target instant or sorcery spell; its controller reveals from the
 * top of their library until an instant or sorcery card, may cast it without paying its mana
 * cost, then shuffles.
 */
class SpellshiftScenarioTest : ScenarioTestBase() {

    private val growth = card("Shift Test Growth") {
        manaCost = "{1}{G}"
        typeLine = "Sorcery"
        spell { effect = Effects.GainLife(2) }
    }
    private val windfall = card("Shift Test Windfall") {
        manaCost = "{6}{G}"
        typeLine = "Sorcery"
        spell { effect = Effects.GainLife(5) }
    }
    private val bear = card("Shift Test Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
    }

    init {
        listOf(growth, windfall, bear).forEach { cardRegistry.register(it) }

        // The opponent (player 2) casts Growth on their turn; player 1 answers with Spellshift.
        fun board(vararg opponentLibrary: String): TestGame {
            val builder = scenario()
                .withPlayers("Player", "Opponent")
                .withCardInHand(1, "Spellshift")
                .withLandsOnBattlefield(1, "Island", 4)
                .withCardInHand(2, "Shift Test Growth")
                .withLandsOnBattlefield(2, "Forest", 2)
                .withCardInLibrary(1, "Island")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            opponentLibrary.forEach { builder.withCardInLibrary(2, it) }
            return builder.build()
        }

        fun TestGame.libraryNames(playerNumber: Int): List<String> =
            state.getLibrary(if (playerNumber == 1) player1Id else player2Id)
                .map { state.getEntity(it)!!.get<CardComponent>()!!.name }

        fun TestGame.shiftTheGrowth() {
            castSpell(2, "Shift Test Growth").error shouldBe null
            passPriority()
            castSpellTargetingStackSpell(1, "Spellshift", "Shift Test Growth").error shouldBe null
            resolveStack()
        }

        test("counters the spell and its controller casts the revealed sorcery for free") {
            val game = board("Forest", "Shift Test Bear", "Shift Test Windfall", "Plains")
            game.shiftTheGrowth()

            withClue("the countered spell's controller is offered the free cast") {
                game.hasPendingDecision() shouldBe true
                game.state.pendingDecision!!.playerId shouldBe game.player2Id
            }
            game.answerYesNo(true)
            game.resolveStack()

            withClue("Growth was countered; Windfall resolved for its controller without mana") {
                game.isInGraveyard(2, "Shift Test Growth") shouldBe true
                game.isInGraveyard(2, "Shift Test Windfall") shouldBe true
                game.getLifeTotal(2) shouldBe 25
                game.getLifeTotal(1) shouldBe 20
            }
            withClue("the other revealed cards stayed in the library, which was shuffled") {
                game.libraryNames(2) shouldContainExactlyInAnyOrder listOf("Forest", "Shift Test Bear", "Plains")
            }
            withClue("Spellshift's caster's library is untouched") {
                game.libraryNames(1) shouldBe listOf("Island")
            }
        }

        test("a declined card is shuffled back into the library") {
            val game = board("Forest", "Shift Test Bear", "Shift Test Windfall", "Plains")
            game.shiftTheGrowth()
            game.answerYesNo(false)
            game.resolveStack()

            game.isInGraveyard(2, "Shift Test Growth") shouldBe true
            game.getLifeTotal(2) shouldBe 20
            game.libraryNames(2) shouldContainExactlyInAnyOrder
                listOf("Forest", "Shift Test Bear", "Shift Test Windfall", "Plains")
        }

        test("with no instant or sorcery in the library, the whole library is revealed and shuffled") {
            val game = board("Forest", "Shift Test Bear", "Plains")
            game.shiftTheGrowth()

            withClue("there is nothing to cast, so nobody is asked") {
                game.hasPendingDecision() shouldBe false
            }
            game.isInGraveyard(2, "Shift Test Growth") shouldBe true
            game.getLifeTotal(2) shouldBe 20
            game.libraryNames(2) shouldContainExactlyInAnyOrder listOf("Forest", "Shift Test Bear", "Plains")
        }
    }
}
