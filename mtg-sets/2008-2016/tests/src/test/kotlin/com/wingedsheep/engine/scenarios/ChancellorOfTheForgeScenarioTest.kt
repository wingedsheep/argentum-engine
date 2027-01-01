package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.KeepHand
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mbs.cards.GoForTheThroat
import com.wingedsheep.mtg.sets.definitions.nph.cards.ChancellorOfTheForge
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Chancellor of the Forge — the opening-hand reveal makes one Phyrexian Goblin at the game's first
 * upkeep; entering makes one for each creature its controller has as the trigger resolves.
 */
class ChancellorOfTheForgeScenarioTest : FunSpec({

    fun GameTestDriver.goblins(player: EntityId): List<EntityId> =
        getCreatures(player).filter { state.projectedState.hasSubtype(it, "Goblin") }

    fun GameTestDriver.shouldBeHastyPhyrexianGoblin(token: EntityId) {
        val projected = state.projectedState
        projected.getPower(token) shouldBe 1
        projected.getToughness(token) shouldBe 1
        projected.getColors(token) shouldBe setOf(Color.RED.name)
        projected.hasSubtype(token, "Phyrexian") shouldBe true
        projected.hasSubtype(token, "Goblin") shouldBe true
        projected.hasKeyword(token, Keyword.HASTE) shouldBe true
    }

    /** A real game start with the Chancellor in P1's opening hand and P2 as the starting player. */
    fun openingHandWithChancellor(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + ChancellorOfTheForge + GoForTheThroat)
        d.initGame(
            Deck.of("Chancellor of the Forge" to 1, "Mountain" to 39),
            Deck.of("Mountain" to 40),
            skipMulligans = false,
            startingPlayer = 1
        )
        var s = d.state
        val p1 = d.player1
        val chancellor = s.getLibrary(p1).firstOrNull {
            s.getEntity(it)?.get<CardComponent>()?.name == "Chancellor of the Forge"
        }
        if (chancellor != null) {
            val swapped = s.getHand(p1).first()
            s = s.removeFromZone(ZoneKey(p1, Zone.LIBRARY), chancellor).addToZone(ZoneKey(p1, Zone.HAND), chancellor)
                .removeFromZone(ZoneKey(p1, Zone.HAND), swapped).addToZone(ZoneKey(p1, Zone.LIBRARY), swapped)
            d.replaceState(s)
        }
        d.submit(KeepHand(d.player2)).error shouldBe null
        d.submit(KeepHand(d.player1)).error shouldBe null
        d.passEmptyOpeningHands()
        return d
    }

    /** The active player, with a Courser beside them and one across the table, resolves the Chancellor. */
    fun chancellorEntersWithTriggerOnStack(): Pair<GameTestDriver, EntityId> {
        val d = GameTestDriver().apply {
            registerCards(TestCards.all + ChancellorOfTheForge + GoForTheThroat)
            initMirrorMatch(deck = Deck.of("Mountain" to 40))
            passPriorityUntil(Step.PRECOMBAT_MAIN)
        }
        val me = d.activePlayer!!
        d.putCreatureOnBattlefield(me, "Centaur Courser")
        d.putCreatureOnBattlefield(d.getOpponent(me), "Centaur Courser")
        val chancellor = d.putCardInHand(me, "Chancellor of the Forge")
        d.giveMana(me, Color.RED, 7)
        d.castSpell(me, chancellor).error shouldBe null
        d.bothPass()
        d.getCreatures(me).contains(chancellor) shouldBe true
        d.stackSize shouldBe 1
        return d to chancellor
    }

    test("revealed: one Goblin at the game's first upkeep, even on the opponent's turn, and only once") {
        val d = openingHandWithChancellor()
        d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        d.answerOpeningHand(d.player1, use = true).error shouldBe null

        d.passPriorityUntil(Step.UPKEEP)
        d.activePlayer shouldBe d.player2
        d.bothPass()
        d.goblins(d.player1) shouldHaveSize 1
        d.goblins(d.player2).shouldBeEmpty()
        d.shouldBeHastyPhyrexianGoblin(d.goblins(d.player1).single())
        d.state.delayedTriggers shouldBe emptyList()

        d.passPriorityUntil(Step.UPKEEP, d.player1)
        d.stackSize shouldBe 0
        d.goblins(d.player1) shouldHaveSize 1
    }

    test("not revealed: no Goblin at the first upkeep") {
        val d = openingHandWithChancellor()
        d.answerOpeningHand(d.player1, use = false).error shouldBe null
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        d.goblins(d.player1).shouldBeEmpty()
        d.goblins(d.player2).shouldBeEmpty()
    }

    test("enters: one Goblin per creature you control, counting the Chancellor but not opposing creatures") {
        val (d, _) = chancellorEntersWithTriggerOnStack()
        val me = d.activePlayer!!
        d.bothPass()
        d.goblins(me) shouldHaveSize 2
        d.goblins(me).forEach { d.shouldBeHastyPhyrexianGoblin(it) }
        d.goblins(d.getOpponent(me)).shouldBeEmpty()
    }

    test("X is counted on resolution: a Chancellor destroyed in response is not counted") {
        val (d, chancellor) = chancellorEntersWithTriggerOnStack()
        val me = d.activePlayer!!
        val opp = d.getOpponent(me)
        d.passPriority(me).error shouldBe null
        val blade = d.putCardInHand(opp, "Go for the Throat")
        d.giveMana(opp, Color.BLACK, 2)
        d.castSpell(opp, blade, listOf(chancellor)).error shouldBe null
        d.bothPass()
        d.getCreatures(me).contains(chancellor) shouldBe false
        d.stackSize shouldBe 1

        d.bothPass()
        d.goblins(me) shouldHaveSize 1
    }
})
