package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.m12.cards.PhantasmalImage
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Phantasmal Image {1}{U} — Creature — Illusion 0/0 (M12 #72).
 * "You may have this creature enter as a copy of any creature on the battlefield, except it's an
 *  Illusion in addition to its other types and it has 'When this creature becomes the target of a
 *  spell or ability, sacrifice it.'"
 *
 * Pins the copy exceptions: the Image copies the creature but is also an Illusion with the
 * sacrifice trigger, and both exceptions are copiable — a second Image copying the first is an
 * Illusion with two instances of the trigger.
 */
class PhantasmalImageScenarioTest : FunSpec({

    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(PhantasmalImage))
        it.initMirrorMatch(Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun card(d: GameTestDriver, id: EntityId) = d.state.getEntity(id)!!.get<CardComponent>()!!

    fun castImage(d: GameTestDriver, copyOf: EntityId?): EntityId {
        val id = d.putCardInHand(d.player1, "Phantasmal Image")
        d.giveMana(d.player1, Color.BLUE, 2)
        d.castSpell(d.player1, id).error shouldBe null
        d.bothPass().error shouldBe null
        d.submitCardSelection(d.player1, listOfNotNull(copyOf)).error shouldBe null
        return id
    }

    fun resolveStack(d: GameTestDriver) {
        var guard = 0
        while (d.state.stack.isNotEmpty() && guard++ < 10) d.bothPass().error shouldBe null
    }

    test("enters as a copy of the chosen creature that is also an Illusion") {
        val d = driver()
        val bears = d.putPermanentOnBattlefield(d.player2, "Grizzly Bears")
        val image = castImage(d, bears)

        val c = card(d, image)
        c.name shouldBe "Grizzly Bears"
        c.baseStats shouldBe card(d, bears).baseStats
        c.copyTriggeredAbilities.size shouldBe 1
        d.state.projectedState.hasSubtype(image, "Bear") shouldBe true
        d.state.projectedState.hasSubtype(image, "Illusion") shouldBe true
        d.state.projectedState.hasSubtype(bears, "Illusion") shouldBe false
    }

    test("becoming the target of a spell sacrifices it and Giant Growth goes to the graveyard") {
        val d = driver()
        val bears = d.putPermanentOnBattlefield(d.player2, "Grizzly Bears")
        val image = castImage(d, bears)

        val growth = d.putCardInHand(d.player1, "Giant Growth")
        d.giveMana(d.player1, Color.GREEN, 1)
        d.castSpell(d.player1, growth, listOf(image)).error shouldBe null
        // The sacrifice trigger goes on the stack above Giant Growth.
        d.state.stack.size shouldBe 2
        resolveStack(d)

        (image in d.state.getZone(d.player1, Zone.GRAVEYARD)) shouldBe true
        (growth in d.state.getZone(d.player1, Zone.GRAVEYARD)) shouldBe true
        d.state.stack.size shouldBe 0
        (bears in d.state.getBattlefield()) shouldBe true
    }

    test("a second Image copying the first is an Illusion with two sacrifice triggers") {
        val d = driver()
        val bears = d.putPermanentOnBattlefield(d.player2, "Grizzly Bears")
        val first = castImage(d, bears)
        val second = castImage(d, first)

        card(d, second).name shouldBe "Grizzly Bears"
        card(d, second).copyTriggeredAbilities.size shouldBe 2
        d.state.projectedState.hasSubtype(second, "Illusion") shouldBe true
    }

    test("declining the copy leaves a 0/0 Illusion that dies") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, "Grizzly Bears")
        val image = castImage(d, null)
        (image in d.state.getZone(d.player1, Zone.GRAVEYARD)) shouldBe true
    }
})
