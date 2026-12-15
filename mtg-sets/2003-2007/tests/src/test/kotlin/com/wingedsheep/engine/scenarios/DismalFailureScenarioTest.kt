package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.permissions.MayPlayPermission
import com.wingedsheep.engine.state.permissions.addMayPlayPermission
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.DismalFailure
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Dismal Failure — "Counter target spell. Its controller discards a card."
 *
 * "Its controller" is the player who cast the spell, read after the counter has put the card into
 * its owner's graveyard (CR 608.2h): when the caster cast a card they don't own, the caster
 * discards, not the owner.
 */
class DismalFailureScenarioTest : FunSpec({
    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(DismalFailure))
        initMirrorMatch(Deck.of("Island" to 40), startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.counter(spell: com.wingedsheep.sdk.model.EntityId) {
        passPriority(player1).error shouldBe null
        val failure = putCardInHand(player2, "Dismal Failure")
        giveMana(player2, Color.BLUE, 4)
        castSpellWithTargets(player2, failure, listOf(ChosenTarget.Spell(spell))).error shouldBe null
        bothPass().error shouldBe null
    }

    test("counters the spell and its controller discards a card of their choice") {
        val d = driver()
        val keep = d.putCardInHand(d.player1, "Plains")
        val toss = d.putCardInHand(d.player1, "Grizzly Bears")
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, bolt, listOf(d.player2)).error shouldBe null
        d.counter(bolt)

        val discard = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        discard.playerId shouldBe d.player1
        discard.options shouldContainExactlyInAnyOrder d.getHand(d.player1)
        d.submitCardSelection(d.player1, listOf(toss)).error shouldBe null

        d.getGraveyard(d.player1) shouldContainExactlyInAnyOrder listOf(bolt, toss)
        d.getGraveyard(d.player2).size shouldBe 1 // Dismal Failure itself
        d.getHand(d.player1) shouldContain keep
        d.getLifeTotal(d.player2) shouldBe 20
    }

    test("a spell cast from another player's zone: its caster discards, not the card's owner") {
        val d = driver()
        val casterCard = d.putCardInHand(d.player1, "Grizzly Bears")
        val ownerCard = d.putCardInHand(d.player2, "Plains")
        // player2 owns the Bolt; player1 may cast it from exile.
        val bolt = d.putCardInExile(d.player2, "Lightning Bolt")
        val (permission, withId) = d.state.newEntity()
        d.replaceState(
            withId.addMayPlayPermission(MayPlayPermission(permission, setOf(bolt), d.player1, timestamp = withId.timestamp))
        )
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, bolt, listOf(d.player2)).error shouldBe null
        d.counter(bolt)

        d.getGraveyard(d.player2) shouldContain bolt
        val discard = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        discard.playerId shouldBe d.player1
        discard.options shouldContainExactlyInAnyOrder d.getHand(d.player1)
        d.submitCardSelection(d.player1, listOf(casterCard)).error shouldBe null

        d.getGraveyard(d.player1) shouldContain casterCard
        d.getHand(d.player2) shouldContain ownerCard
    }
})
