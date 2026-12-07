package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.MultiplyTokenCreation
import com.wingedsheep.sdk.scripting.ScaleCounterPlacement
import com.wingedsheep.sdk.scripting.events.Recipient
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Devour (CR 702.82) on tokens a [com.wingedsheep.sdk.scripting.effects.CreateTokenEffect] creates
 * with `devour` — "create a 1/1 … Dragon creature token with flying and devour 2" (Dragon
 * Broodmother).
 *
 * | Rule | Test |
 * |---|---|
 * | CR 702.82a — sacrifice any number as it enters; N × that many counters | "devouring two …" |
 * | CR 702.82a — "any number" includes zero | "devouring nothing …" |
 * | nothing to sacrifice → no question | "with nothing to sacrifice …" |
 * | as-enters: counters are there on arrival, so a 0/0 devourer survives | "a 0/0 devour token …" |
 * | each token's devour applies separately; tokens entering together can't devour each other | "doubled devour tokens …" |
 * | the token count is fixed before devour; sacrificing a creature doubler doesn't shrink it | "devouring the creature …" |
 * | the counters are put on as it enters, so counter-placement replacements apply | "devour's counters …" |
 */
class CreatedTokenDevourTest : ScenarioTestBase() {

    private val broodmaker = card("Test Devour Brood") {
        manaCost = "{R}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.CreateToken(
                power = 1, toughness = 1, creatureTypes = setOf("Dragon"), name = "Test Whelp",
                keywords = setOf(Keyword.FLYING), devour = EntersWithDevour(multiplier = 2)
            )
        }
    }

    private val hollowMaker = card("Test Hollow Brood") {
        manaCost = "{R}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.CreateToken(
                power = 0, toughness = 0, creatureTypes = setOf("Ooze"), name = "Test Hollow",
                devour = EntersWithDevour(multiplier = 1)
            )
        }
    }

    private val tokenDoubler = card("Test Brood Doubler") {
        manaCost = "{G}"
        typeLine = "Enchantment"
        replacementEffect(MultiplyTokenCreation())
    }

    /** A creature that doubles tokens (Adrix and Nev-shaped) — devouring it mustn't shrink the event. */
    private val creatureDoubler = card("Test Brood Doubler Beast") {
        manaCost = "{G}"
        typeLine = "Creature — Beast"
        power = 2
        toughness = 2
        replacementEffect(MultiplyTokenCreation())
    }

    private val counterDoubler = card("Test Brood Counter Doubler") {
        manaCost = "{G}"
        typeLine = "Enchantment"
        replacementEffect(
            ScaleCounterPlacement(appliesTo = EventPattern.CounterPlacementEvent(null, Recipient.PermanentYouControl))
        )
    }

    private fun TestGame.countersOn(entityId: EntityId, type: CounterType): Int =
        state.getEntity(entityId)?.get<CountersComponent>()?.getCount(type) ?: 0

    private fun board(vararg permanents: String) = scenario()
        .withPlayers("Player1", "Player2")
        .withLandsOnBattlefield(1, "Mountain", 1)
        .withCardInLibrary(1, "Forest").withCardInLibrary(2, "Forest")
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
        .let { b -> permanents.fold(b) { acc, name -> acc.withCardOnBattlefield(1, name) } }

    init {
        listOf(broodmaker, hollowMaker, tokenDoubler, creatureDoubler, counterDoubler).forEach { cardRegistry.register(it) }

        test("devouring two creatures makes the token enter with four +1/+1 counters") {
            val game = board("Grizzly Bears", "Hill Giant").withCardInHand(1, "Test Devour Brood").build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Test Devour Brood").error shouldBe null
            game.resolveStack()

            val decision = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            decision.options shouldContainExactlyInAnyOrder listOf(bears, giant)
            game.selectCards(listOf(bears, giant)).error shouldBe null

            val whelp = game.findPermanent("Test Whelp")!!
            withClue("devour 2 × two sacrificed") {
                game.isInGraveyard(1, "Grizzly Bears") shouldBe true
                game.isInGraveyard(1, "Hill Giant") shouldBe true
                game.countersOn(whelp, CounterType.PLUS_ONE_PLUS_ONE) shouldBe 4
                game.state.projectedState.getPower(whelp) shouldBe 5
                game.state.projectedState.hasKeyword(whelp, Keyword.DEVOUR) shouldBe true
                game.state.projectedState.hasKeyword(whelp, Keyword.FLYING) shouldBe true
            }
        }

        test("devouring nothing leaves the token a plain 1/1") {
            val game = board("Grizzly Bears").withCardInHand(1, "Test Devour Brood").build()
            game.castSpell(1, "Test Devour Brood").error shouldBe null
            game.resolveStack()
            game.selectCards(emptyList()).error shouldBe null

            val whelp = game.findPermanent("Test Whelp")!!
            game.isInGraveyard(1, "Grizzly Bears") shouldBe false
            game.countersOn(whelp, CounterType.PLUS_ONE_PLUS_ONE) shouldBe 0
        }

        test("with nothing to sacrifice the token enters without a question") {
            val game = board().withCardInHand(1, "Test Devour Brood").build()
            game.castSpell(1, "Test Devour Brood").error shouldBe null
            game.resolveStack()

            game.getPendingDecision() shouldBe null
            game.findPermanents("Test Whelp").size shouldBe 1
        }

        test("a 0/0 devour token that devours enters with its counters and survives") {
            val game = board("Grizzly Bears").withCardInHand(1, "Test Hollow Brood").build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Test Hollow Brood").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bears)).error shouldBe null
            game.resolveStack()

            val hollow = game.findPermanent("Test Hollow")!!
            game.state.projectedState.getToughness(hollow) shouldBe 1
        }

        test("doubled devour tokens each devour separately and can't devour each other") {
            val game = board("Test Brood Doubler", "Grizzly Bears", "Hill Giant")
                .withCardInHand(1, "Test Devour Brood").build()
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            game.castSpell(1, "Test Devour Brood").error shouldBe null
            game.resolveStack()

            val first = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            first.options shouldContainExactlyInAnyOrder listOf(bears, giant)
            game.selectCards(listOf(bears)).error shouldBe null

            val second = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("the first token's pick isn't offered again and no token exists yet to be devoured") {
                second.options shouldContainExactlyInAnyOrder listOf(giant)
                game.findPermanents("Test Whelp").size shouldBe 0
            }
            game.selectCards(listOf(giant)).error shouldBe null

            val whelps = game.findPermanents("Test Whelp")
            whelps.size shouldBe 2
            whelps.map { game.countersOn(it, CounterType.PLUS_ONE_PLUS_ONE) } shouldContainExactlyInAnyOrder listOf(2, 2)
            second.options shouldNotContain bears
        }

        test("devouring the creature that doubled the tokens still creates both") {
            val game = board("Test Brood Doubler Beast", "Grizzly Bears")
                .withCardInHand(1, "Test Devour Brood").build()
            val beast = game.findPermanent("Test Brood Doubler Beast")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Test Devour Brood").error shouldBe null
            game.resolveStack()

            game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            game.selectCards(listOf(beast)).error shouldBe null
            val second = game.getPendingDecision().shouldBeInstanceOf<SelectCardsDecision>()
            withClue("a pick for the first token isn't offered again, and isn't gone yet") {
                second.options shouldContainExactlyInAnyOrder listOf(bears)
                game.findPermanent("Test Brood Doubler Beast") shouldBe beast
            }
            game.selectCards(emptyList()).error shouldBe null

            val whelps = game.findPermanents("Test Whelp")
            withClue("the doubled event already set two tokens before the devour sacrifice") {
                whelps.size shouldBe 2
                whelps.map { game.countersOn(it, CounterType.PLUS_ONE_PLUS_ONE) } shouldContainExactlyInAnyOrder listOf(2, 0)
                game.isInGraveyard(1, "Test Brood Doubler Beast") shouldBe true
                game.isInGraveyard(1, "Grizzly Bears") shouldBe false
            }
        }

        test("devour's counters run through counter-placement replacements") {
            val game = board("Test Brood Counter Doubler", "Grizzly Bears")
                .withCardInHand(1, "Test Devour Brood").build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.castSpell(1, "Test Devour Brood").error shouldBe null
            game.resolveStack()
            game.selectCards(listOf(bears)).error shouldBe null

            val whelp = game.findPermanent("Test Whelp")!!
            withClue("devour 2 × one sacrificed, doubled") {
                game.countersOn(whelp, CounterType.PLUS_ONE_PLUS_ONE) shouldBe 4
            }
        }
    }
}
