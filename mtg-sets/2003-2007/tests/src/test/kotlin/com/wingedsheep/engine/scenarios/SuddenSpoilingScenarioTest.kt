package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Sudden Spoiling — split second; until end of turn, creatures target player controls lose all
 * abilities and have base power and toughness 0/2.
 */
class SuddenSpoilingScenarioTest : ScenarioTestBase() {

    /** The opponent's main phase, so they can cast a creature once the spell has resolved. */
    private fun build() = scenario()
        .withPlayers("Caster", "Opponent")
        .withCardInHand(1, "Sudden Spoiling")
        .withLandsOnBattlefield(1, "Swamp", 3)
        .withCardOnBattlefield(1, "Hill Giant")
        .withCardOnBattlefield(2, "Serra Angel")
        .withCardOnBattlefield(2, "Prodigal Sorcerer")
        .withCardInHand(2, "Giant Growth")
        .withCardInHand(2, "Grizzly Bears")
        .withLandsOnBattlefield(2, "Forest", 3)
        .withCardInLibrary(1, "Swamp")
        .withCardInLibrary(2, "Forest")
        .withActivePlayer(2)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .build()

    private fun TestGame.statsOf(id: EntityId) =
        state.projectedState.getPower(id) to state.projectedState.getToughness(id)

    private fun TestGame.opponentCanActivate(id: EntityId) =
        getLegalActions(2).any { (it.action as? ActivateAbility)?.sourceId == id }

    /** The opponent passes, then the caster targets them with Sudden Spoiling. */
    private fun TestGame.castOnOpponent() {
        passPriority().error shouldBe null
        castSpellTargetingPlayer(1, "Sudden Spoiling", 2).error shouldBe null
    }

    init {
        test("the target player's creatures lose all abilities and are 0/2 until end of turn") {
            val game = build()
            val angel = game.findPermanent("Serra Angel")!!
            val sorcerer = game.findPermanent("Prodigal Sorcerer")!!
            val giant = game.findPermanent("Hill Giant")!!
            withClue("before: the Sorcerer can ping") { game.opponentCanActivate(sorcerer) shouldBe true }

            game.castOnOpponent()
            game.resolveStack()

            game.statsOf(angel) shouldBe (0 to 2)
            game.statsOf(sorcerer) shouldBe (0 to 2)
            game.state.projectedState.hasKeyword(angel, Keyword.FLYING) shouldBe false
            game.state.projectedState.hasKeyword(angel, Keyword.VIGILANCE) shouldBe false
            withClue("the opponent has priority again, but the Sorcerer's ability is gone") {
                game.state.priorityPlayerId shouldBe game.player2Id
                game.opponentCanActivate(sorcerer) shouldBe false
            }
            withClue("the caster's creature is untouched") { game.statsOf(giant) shouldBe (3 to 3) }

            game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            game.statsOf(angel) shouldBe (4 to 4)
            game.state.projectedState.hasKeyword(angel, Keyword.FLYING) shouldBe true
            game.statsOf(sorcerer) shouldBe (1 to 1)
        }

        test("existing counters and later pumps apply on top of base 0/2") {
            val game = build()
            val angel = game.findPermanent("Serra Angel")!!
            val sorcerer = game.findPermanent("Prodigal Sorcerer")!!
            game.state = game.state.updateEntity(angel) {
                it.with(CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1)))
            }

            game.castOnOpponent()
            game.resolveStack()
            game.statsOf(angel) shouldBe (1 to 3)

            game.castSpell(2, "Giant Growth", sorcerer).error shouldBe null
            game.resolveStack()
            game.statsOf(sorcerer) shouldBe (3 to 5)
        }

        test("a creature the target player gets after resolution is unaffected") {
            val game = build()
            game.castOnOpponent()
            game.resolveStack()

            game.castSpell(2, "Grizzly Bears").error shouldBe null
            game.resolveStack()
            game.statsOf(game.findPermanent("Grizzly Bears")!!) shouldBe (2 to 2)
        }

        test("split second: the opponent can't cast spells or activate abilities in response") {
            val game = build()
            val angel = game.findPermanent("Serra Angel")!!
            val sorcerer = game.findPermanent("Prodigal Sorcerer")!!
            game.castOnOpponent()
            game.passPriority().error shouldBe null

            game.state.priorityPlayerId shouldBe game.player2Id
            game.opponentCanActivate(sorcerer) shouldBe false
            game.castSpell(2, "Giant Growth", angel).error shouldNotBe null
        }
    }
}
