package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mbs.cards.KnowledgePool
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Knowledge Pool {6} — Artifact (MBS #111).
 * "Imprint — When this artifact enters, each player exiles the top three cards of their library.
 *  Whenever a player casts a spell from their hand, that player exiles it. If the player does, they
 *  may cast a spell from among other cards exiled with this artifact without paying its mana cost."
 *
 * Pins: the imprint exiles three cards from *each* library; the original spell is exiled (never
 * resolves) and isn't among the offered cards; lands in the pile aren't offered; the caster — even
 * an opponent of Knowledge Pool's controller — picks, and may cast a card someone else owns; the
 * free cast (from exile) doesn't retrigger; declining leaves the original exiled; with no nonland
 * card to cast, the original is still exiled; with two Pools, only the one that exiled the original offers.
 */
class KnowledgePoolScenarioTest : FunSpec({

    /**
     * Libraries (top to bottom) — player 1: Centaur Courser, Mountain, Giant Growth;
     * player 2: Lightning Bolt, Mountain, Mountain. Then player 1 casts Knowledge Pool.
     */
    fun setup(stackLibraries: Boolean = true): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + KnowledgePool)
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        if (stackLibraries) {
            d.putCardOnTopOfLibrary(d.player1, "Giant Growth")
            d.putCardOnTopOfLibrary(d.player1, "Mountain")
            d.putCardOnTopOfLibrary(d.player1, "Centaur Courser")
            d.putCardOnTopOfLibrary(d.player2, "Mountain")
            d.putCardOnTopOfLibrary(d.player2, "Mountain")
            d.putCardOnTopOfLibrary(d.player2, "Lightning Bolt")
        }
        val pool = d.putCardInHand(d.player1, "Knowledge Pool")
        d.giveColorlessMana(d.player1, 6)
        d.castSpell(d.player1, pool).error shouldBe null
        var guard = 0
        while ((d.state.stack.isNotEmpty() || d.state.pendingDecision != null) && guard++ < 20) {
            if (d.state.pendingDecision != null) d.autoResolveDecision() else d.bothPass()
        }
        d.findPermanent(d.player1, "Knowledge Pool") shouldNotBe null
        return d
    }

    /**
     * Empty the stack. [caster] answers the Knowledge Pool selection by picking the card named
     * [pick] (or nothing), and aims any spell at [target]. Returns the names offered, or null if no
     * selection was asked for.
     */
    fun GameTestDriver.drain(caster: EntityId, pick: String?, target: EntityId? = null): List<String>? {
        var offered: List<String>? = null
        var guard = 0
        while ((state.stack.isNotEmpty() || state.pendingDecision != null) && guard++ < 60) {
            val decision = state.pendingDecision
            when {
                decision is SelectCardsDecision -> {
                    withClue("the caster, not Knowledge Pool's controller, chooses the free spell") {
                        decision.playerId shouldBe caster
                    }
                    val selectable = decision.options.filterNot { it in decision.nonSelectableOptions }
                    offered = selectable.map { getCardName(it)!! }
                    val chosen = if (pick == null) emptyList() else listOf(selectable.first { getCardName(it) == pick })
                    submitCardSelection(caster, chosen).error shouldBe null
                }
                decision is ChooseTargetsDecision && target != null -> {
                    decision.playerId shouldBe caster
                    submitTargetSelection(caster, listOf(target)).error shouldBe null
                }
                decision != null -> autoResolveDecision()
                else -> bothPass()
            }
        }
        return offered
    }

    test("imprint exiles the top three cards of each player's library") {
        val d = setup()
        d.getExileCardNames(d.player1) shouldContainExactlyInAnyOrder
            listOf("Centaur Courser", "Mountain", "Giant Growth")
        d.getExileCardNames(d.player2) shouldContainExactlyInAnyOrder
            listOf("Lightning Bolt", "Mountain", "Mountain")
    }

    test("a spell cast from hand is exiled and another nonland card in the pool is cast for free") {
        val d = setup()
        val me = d.player1
        val opponent = d.player2

        val bolt = d.putCardInHand(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, bolt, listOf(opponent)).error shouldBe null

        val offered = d.drain(me, pick = "Centaur Courser")
        withClue("the original Bolt and the Mountains aren't offered; the opponent's Bolt is") {
            offered!! shouldContainExactlyInAnyOrder listOf("Centaur Courser", "Giant Growth", "Lightning Bolt")
        }
        withClue("the free Courser resolved; the original Bolt never did") {
            d.findPermanent(me, "Centaur Courser") shouldNotBe null
            d.getLifeTotal(opponent) shouldBe 20
        }
        d.getExileCardNames(me) shouldContainExactlyInAnyOrder
            listOf("Lightning Bolt", "Mountain", "Giant Growth")
    }

    test("an opponent casting from hand chooses, and may cast a card Knowledge Pool's controller owns") {
        val d = setup()
        val me = d.player1
        val opponent = d.player2

        // Hand priority to the opponent with an empty stack.
        d.passPriority(me)
        val bolt = d.putCardInHand(opponent, "Lightning Bolt")
        d.giveMana(opponent, Color.RED, 1)
        d.castSpell(opponent, bolt, listOf(me)).error shouldBe null

        d.drain(opponent, pick = "Centaur Courser")
        withClue("the Courser enters under the caster's control; neither Bolt dealt damage") {
            d.findPermanent(opponent, "Centaur Courser") shouldNotBe null
            d.getLifeTotal(me) shouldBe 20
        }
        withClue("the free spell, cast from exile, didn't retrigger: the opponent's Bolts both stay exiled") {
            d.getExileCardNames(opponent) shouldContainExactlyInAnyOrder
                listOf("Lightning Bolt", "Lightning Bolt", "Mountain", "Mountain")
        }
    }

    test("declining the free cast still exiles the original spell") {
        val d = setup()
        val me = d.player1
        val opponent = d.player2

        val bolt = d.putCardInHand(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, bolt, listOf(opponent)).error shouldBe null

        d.drain(me, pick = null) shouldNotBe null
        d.getLifeTotal(opponent) shouldBe 20
        d.getExile(me).map { d.getCardName(it) } shouldContainExactlyInAnyOrder
            listOf("Lightning Bolt", "Centaur Courser", "Mountain", "Giant Growth")
    }

    test("with only lands in the pool, the original spell is still exiled") {
        val d = setup(stackLibraries = false)
        val me = d.player1
        val opponent = d.player2

        val bolt = d.putCardInHand(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, bolt, listOf(opponent)).error shouldBe null

        val offered = d.drain(me, pick = null)
        withClue("no castable card is offered") { (offered ?: emptyList()) shouldBe emptyList() }
        d.getLifeTotal(opponent) shouldBe 20
        d.getExileCardNames(me) shouldContainExactlyInAnyOrder
            listOf("Lightning Bolt", "Mountain", "Mountain", "Mountain")
    }

    test("with two Knowledge Pools, only the one that exiled the original offers a free cast") {
        val d = setup()
        val me = d.player1
        val opponent = d.player2

        // A second Pool, whose imprint also takes a nonland card (Giant Growth) from player 2.
        d.putCardOnTopOfLibrary(d.player2, "Giant Growth")
        val second = d.putCardInHand(me, "Knowledge Pool")
        d.giveColorlessMana(me, 6)
        d.castSpell(me, second).error shouldBe null
        var guard = 0
        while ((d.state.stack.isNotEmpty() || d.state.pendingDecision != null) && guard++ < 20) {
            if (d.state.pendingDecision != null) d.autoResolveDecision() else d.bothPass()
        }

        val bolt = d.putCardInHand(me, "Lightning Bolt")
        d.giveMana(me, Color.RED, 1)
        d.castSpell(me, bolt, listOf(opponent)).error shouldBe null

        // Both Pools trigger. The first to resolve exiles the Bolt and offers its pile; the other
        // finds the Bolt not exiled with it ("if the player does") and does nothing.
        var selections = 0
        guard = 0
        while ((d.state.stack.isNotEmpty() || d.state.pendingDecision != null) && guard++ < 60) {
            val decision = d.state.pendingDecision
            when {
                decision is SelectCardsDecision -> {
                    selections++
                    d.submitCardSelection(me, emptyList()).error shouldBe null
                }
                decision != null -> d.autoResolveDecision()
                else -> d.bothPass()
            }
        }
        withClue("exactly one Pool offered a free cast") { selections shouldBe 1 }
        d.getLifeTotal(opponent) shouldBe 20
        d.getExileCardNames(me).count { it == "Lightning Bolt" } shouldBe 1
    }
})
