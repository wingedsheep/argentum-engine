package com.wingedsheep.ai.engine

import com.wingedsheep.ai.puzzles.advanceToPriority
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "You can't win the game and your opponents can't lose the game" (Abyssal Persecutor). With an
 * opponent already at 0 life, the Persecutor is the only thing keeping them in the game, so the
 * AI's own removal belongs on it: the moment it leaves, the state-based action ends the game.
 * Read by polarity alone, destroy and bounce only ever hurt their target, and the AI never aimed
 * either at a permanent of its own.
 */
class GameEndDenialRemovalAiTest : ScenarioTestBase() {

    private fun nameOf(game: TestGame, id: EntityId?) =
        id?.let { game.state.getEntity(it)?.get<CardComponent>()?.name }

    private fun chosen(removal: String, opponentLife: Int, theirCreatures: List<String> = listOf("Hill Giant")): Pair<TestGame, CastSpell?> {
        var builder = scenario()
            .withPlayers()
            .withTurnNumber(6)
            .withActivePlayer(1)
            .withLifeTotal(2, opponentLife)
            .withLandsOnBattlefield(1, "Swamp", 3)
            .withLandsOnBattlefield(1, "Island", 1)
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withCardInHand(1, removal)
            .withCardOnBattlefield(1, "Abyssal Persecutor")
        theirCreatures.forEach { builder = builder.withCardOnBattlefield(2, it) }
        val game = builder.build()
            .advanceToPriority(1, Step.PRECOMBAT_MAIN)
        val action = AIPlayer.create(cardRegistry, game.player1Id, AiProfile.LIVE).chooseAction(game.state)
        return game to (action as? CastSpell)
    }

    private fun ChosenTarget.permanentId(): EntityId? = (this as? ChosenTarget.Permanent)?.entityId

    init {
        test("Murder kills its own Persecutor to finish an opponent at 0 life") {
            val (game, cast) = chosen("Murder", opponentLife = 0)
            withClue("chose $cast") {
                nameOf(game, cast?.cardId) shouldBe "Murder"
                nameOf(game, cast?.targets?.singleOrNull()?.permanentId()) shouldBe "Abyssal Persecutor"
            }
        }

        test("Unsummon bounces its own Persecutor to finish an opponent at 0 life") {
            val (game, cast) = chosen("Unsummon", opponentLife = 0)
            withClue("chose $cast") {
                nameOf(game, cast?.cardId) shouldBe "Unsummon"
                nameOf(game, cast?.targets?.singleOrNull()?.permanentId()) shouldBe "Abyssal Persecutor"
            }
        }

        test("Murder kills its own Persecutor when it is the only creature to aim at") {
            val (game, cast) = chosen("Murder", opponentLife = 0, theirCreatures = emptyList())
            withClue("chose $cast") {
                nameOf(game, cast?.targets?.singleOrNull()?.permanentId()) shouldBe "Abyssal Persecutor"
            }
        }

        test("Murder still finds its own Persecutor beside a wide opposing board") {
            val wide = listOf("Serra Angel", "Shivan Dragon", "Hill Giant", "Grizzly Bears", "Craw Wurm", "Air Elemental")
            val (game, cast) = chosen("Murder", opponentLife = 0, theirCreatures = wide)
            withClue("chose $cast") {
                nameOf(game, cast?.targets?.singleOrNull()?.permanentId()) shouldBe "Abyssal Persecutor"
            }
        }

        test("with the opponent still alive the Persecutor is a 6/6 worth keeping") {
            val (game, cast) = chosen("Murder", opponentLife = 10)
            withClue("chose $cast") {
                nameOf(game, cast?.targets?.singleOrNull()?.permanentId()) shouldNotBe "Abyssal Persecutor"
            }
        }

        test("with the opponent alive and nothing else to aim at, Murder stays in hand") {
            val (game, cast) = chosen("Murder", opponentLife = 10, theirCreatures = emptyList())
            withClue("chose $cast") { nameOf(game, cast?.cardId) shouldNotBe "Murder" }
        }

        test("a Shock that cannot remove the Persecutor is not aimed at it") {
            for (theirs in listOf(listOf("Grizzly Bears"), emptyList())) {
                val (game, cast) = chosen("Shock", opponentLife = 0, theirCreatures = theirs)
                withClue("opposing $theirs; chose $cast") {
                    nameOf(game, cast?.targets?.singleOrNull()?.permanentId()) shouldNotBe "Abyssal Persecutor"
                }
            }
        }
    }
}
