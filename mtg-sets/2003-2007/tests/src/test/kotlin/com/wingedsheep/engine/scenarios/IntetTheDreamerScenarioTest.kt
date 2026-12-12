package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.plc.cards.IntetTheDreamer
import com.wingedsheep.mtg.sets.definitions.tsp.cards.MomentaryBlink
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

/**
 * Intet, the Dreamer (PLC #158) — on combat damage to a player, pay {2}{U} to exile the top card of
 * your library face down; look at it for as long as it stays exiled, play it free for as long as
 * Intet remains on the battlefield.
 */
class IntetTheDreamerScenarioTest : FunSpec({

    /** Intet connected; its trigger is on the stack and a Lightning Bolt waits on top. */
    fun connected(): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(IntetTheDreamer, MomentaryBlink))
        d.initMirrorMatch(deck = Deck.of("Island" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val intet = d.putCreatureOnBattlefield(d.player1, "Intet, the Dreamer")
        d.removeSummoningSickness(intet)
        val bolt = d.putCardOnTopOfLibrary(d.player1, "Lightning Bolt")
        repeat(3) { d.putLandOnBattlefield(d.player1, "Island") }

        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(intet), d.player2).error shouldBe null
        var guard = 0
        while (d.state.stack.isEmpty() && guard++ < 10) d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 14
        return Triple(d, intet, bolt)
    }

    fun GameTestDriver.resolveAndPay() {
        bothPass()
        submitYesNo(player1, true).error shouldBe null
        if (state.pendingDecision != null) submitManaAutoPayOrDecline(player1, true).error shouldBe null
    }

    /** Exile and return [intet] in one resolution, so no state-based check sees it gone. */
    fun GameTestDriver.blink(intet: EntityId) {
        val blink = putCardInHand(player1, "Momentary Blink")
        giveMana(player1, Color.WHITE, 2)
        castSpell(player1, blink, listOf(intet)).error shouldBe null
        bothPass()
        state.getBattlefield() shouldContain intet
    }

    fun GameTestDriver.mayLook(card: EntityId, player: EntityId): Boolean =
        state.getEntity(card)?.get<RevealedToComponent>()?.isRevealedTo(player) == true

    test("the exiled card is face down, visible to you alone, and playable for free") {
        val (d, _, bolt) = connected()
        d.resolveAndPay()

        d.getExile(d.player1) shouldContain bolt
        d.state.getEntity(bolt)?.has<FaceDownComponent>() shouldBe true
        d.mayLook(bolt, d.player1) shouldBe true
        d.mayLook(bolt, d.player2) shouldBe false

        withClue("no mana in the pool and no untapped red source") {
            d.castSpell(d.player1, bolt, listOf(d.player2)).error shouldBe null
        }
        d.bothPass()
        d.getLifeTotal(d.player2) shouldBe 11
    }

    test("an Intet that leaves and returns is a new object: you may still look, but not play") {
        val (d, intet, bolt) = connected()
        d.resolveAndPay()
        d.state.mayPlayPermissions.size shouldBe 1

        d.blink(intet)

        d.state.mayPlayPermissions.shouldBeEmpty()
        d.mayLook(bolt, d.player1) shouldBe true
        (d.castSpell(d.player1, bolt, listOf(d.player2)).error != null) shouldBe true
    }

    test("blinked in response to its trigger, it still exiles the card but never grants the play") {
        val (d, intet, bolt) = connected()
        d.blink(intet)
        d.resolveAndPay()

        d.getExile(d.player1) shouldContain bolt
        d.mayLook(bolt, d.player1) shouldBe true
        d.state.mayPlayPermissions.shouldBeEmpty()
    }
})
