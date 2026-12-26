package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ReorderLibraryDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.cmr.cards.OppositionAgent
import com.wingedsheep.mtg.sets.definitions.conflux.cards.PathToExile
import com.wingedsheep.mtg.sets.definitions.csp.cards.PanglacialWurm
import com.wingedsheep.mtg.sets.definitions.fut.cards.AvenMindcensor
import com.wingedsheep.mtg.sets.definitions.grn.cards.BeastWhisperer
import com.wingedsheep.mtg.sets.definitions.iko.cards.DrannithMagistrate
import com.wingedsheep.mtg.sets.definitions.mir.cards.RampantGrowth
import com.wingedsheep.mtg.sets.definitions.mmq.cards.Bribery
import com.wingedsheep.mtg.sets.definitions.som.cards.LeoninArbiter
import com.wingedsheep.mtg.sets.definitions.wth.cards.SageOwl
import com.wingedsheep.mtg.sets.definitions.wth.cards.VeteranExplorer
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Panglacial Wurm (CSP #116; {5}{G}{G}, 9/5 trample) — "While you're searching your library, you may
 * cast this card from your library." The cards here are those its rulings turn on; the general rules
 * are in the rules suite's `CastWhileSearchingTest`.
 */
class PanglacialWurmScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(
            TestCards.all + listOf(
                PanglacialWurm, RampantGrowth, Bribery, SageOwl, AvenMindcensor, LeoninArbiter, PathToExile,
                DrannithMagistrate, OppositionAgent, BeastWhisperer, VeteranExplorer,
            )
        )
        initMirrorMatch(Deck.of("Forest" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.wurms(player: EntityId, count: Int = 1) =
        List(count) { putCardOnTopOfLibrary(player, "Panglacial Wurm") }

    fun GameTestDriver.rampantGrowth(player: EntityId) {
        giveMana(player, Color.GREEN, 2)
        castSpell(player, putCardInHand(player, "Rampant Growth")).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.choice() = state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()

    /** The pending choice is the search's own pick, with no cast offered. */
    fun GameTestDriver.shouldBeSearching(player: EntityId, wurm: EntityId) {
        choice().playerId shouldBe player
        withClue("the pick is among the basics") { choice().options shouldNotContain wurm }
        getCardName(choice().options.first()) shouldBe "Forest"
    }

    test("cast during Rampant Growth off untapped lands; the search finishes before the cast trigger is stacked") {
        val d = driver(); val me = d.player1
        repeat(7) { d.putLandOnBattlefield(me, "Forest") }
        d.putCreatureOnBattlefield(me, "Beast Whisperer")
        val wurm = d.wurms(me).single()
        d.rampantGrowth(me)

        d.choice().playerId shouldBe me
        d.choice().options shouldBe listOf(wurm)
        d.submitCardSelection(me, listOf(wurm)).error shouldBe null

        d.shouldBeSearching(me, wurm)
        d.getUntappedLands(me).size shouldBe 0
        d.getStackSpellNames() shouldBe listOf("Panglacial Wurm", "Rampant Growth")
        val forest = d.choice().options.first()
        d.submitCardSelection(me, listOf(forest)).error shouldBe null

        d.state.getBattlefield() shouldContain forest
        withClue("the Whisperer's trigger is above the Wurm, and the active player has priority") {
            d.state.stack.size shouldBe 2
            d.state.stack.first() shouldBe wurm
            d.assertPriority(me)
        }
        val hand = d.getHandSize(me)
        d.bothPass()
        d.getHandSize(me) shouldBe hand + 1
        d.bothPass()
        d.state.getBattlefield() shouldContain wurm
    }

    test("several Wurms in one search; no offer once the mana is gone") {
        val d = driver(); val me = d.player1
        val (first, second, third) = d.wurms(me, 3)
        d.giveMana(me, Color.GREEN, 14)
        d.rampantGrowth(me)
        d.submitCardSelection(me, listOf(second)).error shouldBe null
        d.choice().options.toSet() shouldBe setOf(first, third)
        d.submitCardSelection(me, listOf(first)).error shouldBe null
        d.shouldBeSearching(me, third)
    }

    test("an opponent's spell that lets you search: you are offered the cast") {
        val d = driver(); val me = d.player1; val opp = d.player2
        val lions = d.putCreatureOnBattlefield(opp, "Savannah Lions")
        val wurm = d.wurms(opp).single()
        d.giveMana(opp, Color.GREEN, 7)
        d.giveMana(me, Color.WHITE, 1)
        d.castSpellWithTargets(me, d.putCardInHand(me, "Path to Exile"), listOf(ChosenTarget.Permanent(lions))).error shouldBe null
        d.bothPass()
        d.submitYesNo(opp, true).error shouldBe null
        d.choice().playerId shouldBe opp
        d.submitCardSelection(opp, listOf(wurm)).error shouldBe null
        d.shouldBeSearching(opp, wurm)
        d.getController(wurm) shouldBe opp
    }

    test("each player searching their library gets their own offer") {
        val d = driver(); val me = d.player1; val opp = d.player2
        val explorer = d.putCreatureOnBattlefield(me, "Veteran Explorer")
        val mine = d.wurms(me).single(); val theirs = d.wurms(opp).single()
        d.giveMana(me, Color.GREEN, 7); d.giveMana(opp, Color.GREEN, 7)
        d.giveMana(me, Color.RED, 1)
        d.castSpellWithTargets(me, d.putCardInHand(me, "Lightning Bolt"), listOf(ChosenTarget.Permanent(explorer))).error shouldBe null
        d.bothPass(); d.bothPass()
        val offers = mutableListOf<Pair<EntityId, EntityId>>()
        var guard = 0
        while (d.state.pendingDecision != null && guard++ < 12) {
            val pending = d.state.pendingDecision!!
            if (pending is SelectCardsDecision) {
                val wurm = pending.options.firstOrNull { it == mine || it == theirs }
                if (wurm != null) offers += pending.playerId to wurm
                d.submitCardSelection(pending.playerId, listOfNotNull(wurm)).error shouldBe null
            } else d.submitYesNo(pending.playerId, true).error shouldBe null
        }
        offers shouldBe listOf(me to mine, opp to theirs)
        d.state.stack shouldBe listOf(mine, theirs)
    }

    test("Bribery: neither player is offered a Wurm") {
        val d = driver(); val me = d.player1; val opp = d.player2
        val theirs = d.wurms(opp).single(); val mine = d.wurms(me).single()
        d.giveMana(opp, Color.GREEN, 7)
        d.giveMana(me, Color.GREEN, 7)
        d.giveMana(me, Color.BLUE, 5)
        d.castSpellWithTargets(me, d.putCardInHand(me, "Bribery"), listOf(ChosenTarget.Player(opp))).error shouldBe null
        d.bothPass()
        d.choice().playerId shouldBe me
        d.choice().options shouldNotContain mine
        d.submitCardSelection(me, listOf(theirs)).error shouldBe null
        withClue("found, not cast") {
            d.state.stack.size shouldBe 0
            d.getController(theirs) shouldBe me
        }
    }

    test("Sage Owl only looks at cards") {
        val d = driver(); val me = d.player1
        val wurm = d.wurms(me).single()
        d.giveMana(me, Color.GREEN, 7)
        d.giveMana(me, Color.BLUE, 2)
        d.castSpell(me, d.putCardInHand(me, "Sage Owl")).error shouldBe null
        d.bothPass(); d.bothPass()
        withClue("the first thing asked is the order, with the Wurm among the four cards") {
            d.state.pendingDecision.shouldBeInstanceOf<ReorderLibraryDecision>().cards shouldContain wurm
        }
    }

    test("under Aven Mindcensor only a Wurm among the four cards looked at is offered") {
        for (depth in listOf(3, 4)) {
            val d = driver(); val me = d.player1
            d.putPermanentOnBattlefield(d.player2, "Aven Mindcensor")
            val wurm = d.wurms(me).single()
            repeat(depth) { d.putCardOnTopOfLibrary(me, "Forest") }
            d.giveMana(me, Color.GREEN, 7)
            d.rampantGrowth(me)
            withClue("$depth cards above it") { (d.choice().options == listOf(wurm)) shouldBe (depth == 3) }
        }
    }

    test("no search, no offer: Leonin Arbiter") {
        val d = driver(); val me = d.player1
        d.putPermanentOnBattlefield(d.player2, "Leonin Arbiter")
        d.wurms(me)
        d.giveMana(me, Color.GREEN, 7)
        d.rampantGrowth(me)
        d.choiceOrNone() shouldBe emptyList()
        d.state.stack.size shouldBe 0
    }

    test("Drannith Magistrate forbids the cast") {
        val d = driver(); val me = d.player1
        d.putPermanentOnBattlefield(d.player2, "Drannith Magistrate")
        val wurm = d.wurms(me).single()
        d.giveMana(me, Color.GREEN, 7)
        d.rampantGrowth(me)
        d.shouldBeSearching(me, wurm)
    }

    test("Opposition Agent's controller decides the cast, which the searcher makes and pays for") {
        val d = driver(); val me = d.player1; val opp = d.player2
        d.putPermanentOnBattlefield(opp, "Opposition Agent")
        val wurm = d.wurms(me).single()
        d.giveMana(me, Color.GREEN, 7)
        d.rampantGrowth(me)
        d.choice().options shouldBe listOf(wurm)
        d.state.actorFor(d.choice().playerId) shouldBe opp
        d.submitCardSelection(me, listOf(wurm)).error shouldBe null
        d.getController(wurm) shouldBe me
        val forest = d.choice().options.first()
        d.submitCardSelection(d.choice().playerId, listOf(forest)).error shouldBe null
        d.getExile(me) shouldContain forest
        withClue("the control is over with the search") { d.state.actorFor(me) shouldBe me }
        d.bothPass()
        d.getController(wurm) shouldBe me
    }
})

private fun GameTestDriver.choiceOrNone(): List<EntityId> =
    (state.pendingDecision as? SelectCardsDecision)?.options.orEmpty()
