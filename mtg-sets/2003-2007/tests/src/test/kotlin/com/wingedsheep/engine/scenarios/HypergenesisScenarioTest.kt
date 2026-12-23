package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.SuspendCardFromHand
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Hypergenesis
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Hypergenesis — Suspend 3—{1}{G}{G}. Starting with you, each player may put an artifact, creature,
 * enchantment, or land card from their hand onto the battlefield. Repeat until no one does.
 */
class HypergenesisScenarioTest : ScenarioTestBase() {

    /**
     * Suspend Hypergenesis, wait out its time counters and cast it, up to its first choice. Both
     * libraries hold only Lightning Bolt, so the cards drawn meanwhile can't be put down.
     */
    private fun resolving(hand1: List<String>, hand2: List<String>): TestGame {
        val game = scenario().withPlayers()
            .withLandsOnBattlefield(1, "Forest", 3)
            .withCardInHand(1, "Hypergenesis")
            .also { b ->
                hand1.forEach { b.withCardInHand(1, it) }
                hand2.forEach { b.withCardInHand(2, it) }
                repeat(10) { b.withCardInLibrary(1, "Lightning Bolt").withCardInLibrary(2, "Lightning Bolt") }
            }
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()
        val card = game.findCardsInHand(1, "Hypergenesis").single()
        game.execute(SuspendCardFromHand(game.player1Id, card)).error shouldBe null
        repeat(3) {
            game.hasPendingDecision() shouldBe false
            do {
                game.passUntilPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                game.passUntilPhase(Phase.BEGINNING, Step.UPKEEP)
            } while (game.state.activePlayerId != game.player1Id)
            game.resolveStack()
        }
        game.answerYesNo(true).error shouldBe null
        game.resolveStack()
        return game
    }

    /** Check that [player] is the one choosing from exactly [offered], then put [put] down (or pass). */
    private fun TestGame.choose(player: Int, offered: List<String>, put: String?) {
        val decision = getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe if (player == 1) player1Id else player2Id
        decision.options shouldContainExactlyInAnyOrder offered.map { findCardsInHand(player, it).single() }
        val result = if (put == null) skipSelection() else selectCards(findCardsInHand(player, put))
        result.error shouldBe null
    }

    /** [player] holds only cards they can't put down, and is asked all the same so the hand stays hidden. */
    private fun TestGame.nothingToPut(player: Int) = choose(player, offered = emptyList(), put = null)

    init {
        test("rounds repeat until nobody puts a card down, and triggers wait for the end") {
            val game = resolving(
                hand1 = listOf("Grizzly Bears", "Soul Warden"),
                hand2 = listOf("Hill Giant", "Chandra Nalaar")
            )
            game.choose(1, offered = listOf("Grizzly Bears", "Soul Warden"), put = "Grizzly Bears")
            withClue("a planeswalker card isn't offered") {
                game.choose(2, offered = listOf("Hill Giant"), put = null)
            }
            game.choose(1, offered = listOf("Soul Warden"), put = "Soul Warden")
            game.getLifeTotal(1) shouldBe 20
            withClue("player 2 passed last round but is asked again") {
                game.choose(2, offered = listOf("Hill Giant"), put = "Hill Giant")
            }
            game.nothingToPut(1)
            game.nothingToPut(2)

            game.hasPendingDecision() shouldBe false
            game.isInGraveyard(1, "Hypergenesis") shouldBe true
            withClue("Soul Warden's trigger went on the stack only now") {
                game.getLifeTotal(1) shouldBe 20
                game.state.stack.size shouldBe 1
            }
            game.resolveStack()
            withClue("only Hill Giant entered after Soul Warden") { game.getLifeTotal(1) shouldBe 21 }
            for (name in listOf("Grizzly Bears", "Soul Warden", "Hill Giant")) game.isOnBattlefield(name) shouldBe true
            game.isInHand(2, "Chandra Nalaar") shouldBe true
        }

        test("one round in which everyone passes ends it") {
            val game = resolving(hand1 = listOf("Grizzly Bears"), hand2 = listOf("Hill Giant"))
            game.choose(1, offered = listOf("Grizzly Bears"), put = null)
            game.choose(2, offered = listOf("Hill Giant"), put = null)

            game.hasPendingDecision() shouldBe false
            game.isInHand(1, "Grizzly Bears") shouldBe true
            game.isInHand(2, "Hill Giant") shouldBe true
            game.isInGraveyard(1, "Hypergenesis") shouldBe true
        }

        test("the player putting an Aura down chooses what it enchants, and it keeps the process going") {
            val game = resolving(hand1 = listOf("Grizzly Bears", "Plains"), hand2 = listOf("Pacifism"))
            game.choose(1, offered = listOf("Grizzly Bears", "Plains"), put = "Grizzly Bears")
            game.choose(2, offered = listOf("Pacifism"), put = null)
            game.choose(1, offered = listOf("Plains"), put = null)
            game.choose(2, offered = listOf("Pacifism"), put = "Pacifism")

            val bears = game.findPermanent("Grizzly Bears")!!
            game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>().playerId shouldBe game.player2Id
            game.selectTargets(listOf(bears)).error shouldBe null
            val aura = game.findPermanent("Pacifism")!!
            game.state.getEntity(aura)!!.get<AttachedToComponent>()!!.targetId shouldBe bears

            withClue("the Aura was the only card put down that round") {
                game.choose(1, offered = listOf("Plains"), put = "Plains")
            }
            game.nothingToPut(2)
            game.nothingToPut(1)
            game.nothingToPut(2)
            game.hasPendingDecision() shouldBe false
            game.isOnBattlefield("Plains") shouldBe true
        }

        test("an Aura with nothing to enchant stays in hand and doesn't repeat the process") {
            val game = resolving(hand1 = listOf("Holy Strength"), hand2 = emptyList())
            game.choose(1, offered = listOf("Holy Strength"), put = "Holy Strength")
            game.nothingToPut(2)

            game.hasPendingDecision() shouldBe false
            game.isInHand(1, "Holy Strength") shouldBe true
            game.isInGraveyard(1, "Hypergenesis") shouldBe true
        }

        test("it is green but has no mana cost, so it can't be cast from hand") {
            Hypergenesis.colors shouldBe setOf(Color.GREEN)
            val game = scenario().withPlayers()
                .withLandsOnBattlefield(1, "Forest", 4)
                .withCardInHand(1, "Hypergenesis")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.castSpell(1, "Hypergenesis").error shouldNotBe null
            game.isInHand(1, "Hypergenesis") shouldBe true
        }
    }
}
