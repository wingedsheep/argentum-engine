package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/** Scenario tests for Act of Aggression (NPH #78) — {3}{R/P}{R/P} Instant. */
class ActOfAggressionScenarioTest : ScenarioTestBase() {

    private fun board(mountains: Int, life: Int = 20, giantTapped: Boolean = false, aura: Boolean = false): TestGame {
        val builder = scenario()
            .withPlayers("Player1", "Player2")
            .withCardInHand(1, "Act of Aggression")
            .withLandsOnBattlefield(1, "Mountain", mountains)
            .withCardOnBattlefield(1, "Grizzly Bears")
            .withCardOnBattlefield(2, "Hill Giant", tapped = giantTapped)
            .withCardInLibrary(1, "Mountain")
            .withCardInLibrary(2, "Mountain")
            .withLifeTotal(1, life)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        if (aura) builder.withCardAttachedTo(2, "Holy Strength", "Hill Giant")
        return builder.build()
    }

    init {
        context("Act of Aggression") {
            test("steals and untaps a tapped creature, which attacks and then goes home") {
                val game = board(mountains = 5, giantTapped = true)
                val giant = game.findPermanent("Hill Giant")!!

                game.castSpell(1, "Act of Aggression", giant).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 20
                game.state.projectedState.getController(giant) shouldBe game.player1Id
                game.state.projectedState.hasKeyword(giant, Keyword.HASTE) shouldBe true
                game.state.getEntity(giant)?.get<TappedComponent>() shouldBe null

                game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
                game.declareAttackers(mapOf("Hill Giant" to 2)).error shouldBe null
                game.passUntilPhase(Phase.POSTCOMBAT_MAIN, Step.POSTCOMBAT_MAIN)
                game.getLifeTotal(2) shouldBe 17

                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
                withClue("control and haste end with the turn") {
                    game.state.projectedState.getController(giant) shouldBe game.player2Id
                    game.state.projectedState.hasKeyword(giant, Keyword.HASTE) shouldBe false
                }
            }

            test("three mana and 4 life pay for it") {
                val game = board(mountains = 3)
                val giant = game.findPermanent("Hill Giant")!!

                game.castSpell(1, "Act of Aggression", giant).error shouldBe null
                game.resolveStack()

                game.getLifeTotal(1) shouldBe 16
                game.state.projectedState.getController(giant) shouldBe game.player1Id
            }

            test("at 1 life a Phyrexian pip can't be paid with life, only with red mana") {
                val short = board(mountains = 4, life = 1)
                short.castSpell(1, "Act of Aggression", short.findPermanent("Hill Giant")!!).error shouldNotBe null

                val full = board(mountains = 5, life = 1)
                full.castSpell(1, "Act of Aggression", full.findPermanent("Hill Giant")!!).error shouldBe null
                full.getLifeTotal(1) shouldBe 1
            }

            test("can't target a creature you control") {
                val game = board(mountains = 5)
                game.castSpell(1, "Act of Aggression", game.findPermanent("Grizzly Bears")!!).error shouldNotBe null
            }

            test("an untapped creature is a legal target, and its Aura stays with its controller") {
                val game = board(mountains = 5, aura = true)
                val giant = game.findPermanent("Hill Giant")!!
                val aura = game.findPermanent("Holy Strength")!!

                game.castSpell(1, "Act of Aggression", giant).error shouldBe null
                game.resolveStack()

                game.state.projectedState.getController(giant) shouldBe game.player1Id
                game.state.projectedState.getController(aura) shouldBe game.player2Id
                withClue("Holy Strength still enchants the stolen Giant") {
                    game.state.projectedState.getPower(giant) shouldBe 4
                }
            }
        }
    }
}
