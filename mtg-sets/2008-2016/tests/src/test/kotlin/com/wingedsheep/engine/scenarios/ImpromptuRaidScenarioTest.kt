package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.shm.cards.ImpromptuRaid
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Impromptu Raid (SHM #209) — "{2}{R/G}: Reveal the top card of your library. If it isn't a
 * creature card, put it into your graveyard. Otherwise, put that card onto the battlefield. That
 * creature gains haste. Sacrifice it at the beginning of the next end step."
 *
 * The two branches are the split of one revealed card, and the creature branch has to carry the
 * moved card's identity into both the haste grant and the delayed sacrifice — so the test drives
 * a creature all the way to the end step, and checks a non-creature lands in the graveyard with
 * nothing entering play.
 */
class ImpromptuRaidScenarioTest : FunSpec({

    val raidAbility = ImpromptuRaid.activatedAbilities.single().id

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(ImpromptuRaid))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    fun GameTestDriver.activateRaid(me: EntityId, raid: EntityId) {
        giveMana(me, Color.RED, 3)
        submit(
            ActivateAbility(me, raid, raidAbility, paymentStrategy = PaymentStrategy.FromPool)
        ).outcome shouldBe Outcome.Done
        bothPass()
    }

    test("a revealed creature enters with haste and is sacrificed at the next end step") {
        val d = driver()
        val me = d.activePlayer!!
        val raid = d.putPermanentOnBattlefield(me, "Impromptu Raid")
        d.putCardOnTopOfLibrary(me, "Grizzly Bears")

        d.activateRaid(me, raid)

        val bears = d.findPermanent(me, "Grizzly Bears")
        withClue("the creature card is put onto the battlefield") { bears shouldNotBe null }
        withClue("it gains haste") {
            d.state.projectedState.hasKeyword(bears!!, Keyword.HASTE) shouldBe true
        }

        d.passPriorityUntil(Step.END)
        d.bothPass()

        withClue("the delayed trigger sacrifices it at the end step") {
            d.findPermanent(me, "Grizzly Bears") shouldBe null
            d.getGraveyardCardNames(me) shouldContain "Grizzly Bears"
        }
        withClue("the enchantment itself stays") {
            d.findPermanent(me, "Impromptu Raid") shouldNotBe null
        }
    }

    test("a revealed non-creature card is put into the graveyard") {
        val d = driver()
        val me = d.activePlayer!!
        val raid = d.putPermanentOnBattlefield(me, "Impromptu Raid")
        val bolt = d.putCardOnTopOfLibrary(me, "Lightning Bolt")
        val landsBefore = d.getLands(me).size

        d.activateRaid(me, raid)

        d.getGraveyard(me) shouldContain bolt
        withClue("nothing enters the battlefield") {
            d.getLands(me).size shouldBe landsBefore
            d.getPermanents(me) shouldNotContain bolt
        }
    }
})
