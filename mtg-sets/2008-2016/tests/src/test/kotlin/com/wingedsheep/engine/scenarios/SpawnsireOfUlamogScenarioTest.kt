package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * Spawnsire of Ulamog (ROE #11) — "{20}: Cast any number of Eldrazi spells from among cards you own
 * outside the game without paying their mana costs."
 *
 * Outside the game is the owner's sideboard (CR 400.11a). Pinned: only your own Eldrazi sideboard
 * cards are offered; each is cast for free during the ability's resolution, one at a time, ignoring
 * type-based timing; declining stops the loop and leaves the rest outside the game.
 */
class SpawnsireOfUlamogScenarioTest : ScenarioTestBase() {
    init {
        val abilities = cardRegistry.getCard("Spawnsire of Ulamog")!!.script.activatedAbilities
        val spawnAbility = abilities[0].id
        val outsideAbility = abilities[1].id

        fun board(activePlayer: Int = 1) = scenario()
            .withPlayers("Player", "Opponent")
            .withCardOnBattlefield(1, "Spawnsire of Ulamog")
            .withLandsOnBattlefield(1, "Island", 20)
            .withCardInSideboard(1, "Ulamog's Crusher")
            .withCardInSideboard(1, "Kozilek's Predator")
            .withCardInSideboard(1, "Hill Giant")
            .withCardInSideboard(2, "Pathrazer of Ulamog")
            .withActivePlayer(activePlayer)
            .withPriorityPlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        fun TestGame.offeredNames(): List<String> {
            val decision = getPendingDecision() as SelectCardsDecision
            return decision.cardInfo!!.values.map { it.name }
        }

        fun TestGame.pick(name: String) {
            val decision = getPendingDecision() as SelectCardsDecision
            selectCards(listOf(decision.cardInfo!!.entries.first { it.value.name == name }.key))
        }

        test("only your own Eldrazi cards outside the game are offered, and each is cast for free") {
            val game = board()
            val spawnsire = game.findPermanent("Spawnsire of Ulamog")!!
            val result = game.execute(ActivateAbility(game.player1Id, spawnsire, outsideAbility))
            withClue("activate: ${result.error}") { result.error shouldBe null }
            game.resolveStack()

            withClue("non-Eldrazi and the opponent's sideboard stay out") {
                game.offeredNames() shouldContainExactlyInAnyOrder listOf("Ulamog's Crusher", "Kozilek's Predator")
            }
            game.pick("Ulamog's Crusher")
            withClue("the loop offers the remaining Eldrazi card") {
                game.offeredNames() shouldBe listOf("Kozilek's Predator")
            }
            game.pick("Kozilek's Predator")

            withClue("both left the sideboard; nothing left to offer") {
                game.isInSideboard(1, "Ulamog's Crusher") shouldBe false
                game.isInSideboard(1, "Kozilek's Predator") shouldBe false
                game.hasPendingDecision() shouldBe false
            }
            game.resolveStack()
            game.isOnBattlefield("Ulamog's Crusher") shouldBe true
            game.isOnBattlefield("Kozilek's Predator") shouldBe true
            withClue("Hill Giant is not an Eldrazi; it stays outside the game") {
                game.isInSideboard(1, "Hill Giant") shouldBe true
            }
        }

        test("creature spells are cast during the opponent's turn — type-based timing is ignored") {
            val game = board(activePlayer = 2)
            val spawnsire = game.findPermanent("Spawnsire of Ulamog")!!
            game.execute(ActivateAbility(game.player1Id, spawnsire, outsideAbility)).error shouldBe null
            game.resolveStack()
            game.pick("Ulamog's Crusher")
            game.selectCards(emptyList())
            game.resolveStack()
            game.isOnBattlefield("Ulamog's Crusher") shouldBe true
        }

        test("declining casts nothing; the cards stay outside the game") {
            val game = board()
            val spawnsire = game.findPermanent("Spawnsire of Ulamog")!!
            game.execute(ActivateAbility(game.player1Id, spawnsire, outsideAbility)).error shouldBe null
            game.resolveStack()
            game.selectCards(emptyList())

            game.hasPendingDecision() shouldBe false
            game.isInSideboard(1, "Ulamog's Crusher") shouldBe true
            game.isInSideboard(1, "Kozilek's Predator") shouldBe true
        }

        test("{4} makes two Eldrazi Spawn") {
            val game = board()
            val spawnsire = game.findPermanent("Spawnsire of Ulamog")!!
            game.execute(ActivateAbility(game.player1Id, spawnsire, spawnAbility)).error shouldBe null
            game.resolveStack()
            game.findPermanents("Eldrazi Spawn").size shouldBe 2
        }
    }
}
