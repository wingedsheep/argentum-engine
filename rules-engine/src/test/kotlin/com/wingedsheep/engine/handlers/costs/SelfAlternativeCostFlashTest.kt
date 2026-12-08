package com.wingedsheep.engine.handlers.costs

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * [SelfAlternativeCost.asThoughFlash] — "you may cast this creature without paying its mana cost and
 * as though it had flash" (Qasali Ambusher). CR 702.8a: flash lets a spell be cast any time its
 * controller could cast an instant. The rider times only the cast that pays the alternative: the
 * card's normal cast keeps sorcery timing, and the rider can't be borrowed by an untyped alt cast.
 */
class SelfAlternativeCostFlashTest : FunSpec({

    fun freeCreature(name: String, flash: Boolean) = card(name) {
        manaCost = "{1}{G}{G}"
        typeLine = "Creature — Cat"
        power = 2
        toughness = 3
        selfAlternativeCost = SelfAlternativeCost(
            manaCost = ManaCost.ZERO,
            condition = Conditions.YouControl(GameObjectFilter.Land.withSubtype("Forest")),
            asThoughFlash = flash,
        )
    }
    val ambusher = freeCreature("Flash Alt Test Creature", flash = true)
    val sorceryAlt = freeCreature("Sorcery Alt Test Creature", flash = false)

    fun driver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(ambusher, sorceryAlt))
        it.initMirrorMatch(Deck.of("Plains" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun GameTestDriver.castsOf(card: EntityId) =
        legalActions(player1).filter { (it.action as? CastSpell)?.cardId == card }
    fun GameTestDriver.castFree(card: EntityId) = submit(
        CastSpell(player1, card, useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE)
    )

    test("at instant speed only the flash-carrying alternative cast is offered, and it resolves") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Forest")
        val card = d.putCardInHand(d.player1, "Flash Alt Test Creature")
        d.passPriorityUntil(Step.BEGIN_COMBAT)
        d.giveMana(d.player1, Color.GREEN, 3)

        val offered = d.castsOf(card)
        offered.map { it.actionType } shouldBe listOf("CastWithAlternativeCost")
        (offered.single().action as CastSpell).alternativeCostType shouldBe AlternativeCostType.SELF_ALTERNATIVE
        offered.single().description shouldBe "Cast Flash Alt Test Creature (Free)"

        d.submitExpectFailure(CastSpell(d.player1, card))
        d.castFree(card).error shouldBe null
        d.bothPass()
        d.findPermanent(d.player1, "Flash Alt Test Creature") shouldNotBe null
    }

    test("in a main phase both the normal and the alternative cast are offered") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Forest")
        val card = d.putCardInHand(d.player1, "Flash Alt Test Creature")
        d.giveMana(d.player1, Color.GREEN, 3)

        d.castsOf(card).map { it.actionType }.toSet() shouldBe setOf("CastSpell", "CastWithAlternativeCost")
    }

    test("an untyped alternative cast can't borrow the rider's timing") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Forest")
        val card = d.putCardInHand(d.player1, "Flash Alt Test Creature")
        d.passPriorityUntil(Step.BEGIN_COMBAT)

        d.submitExpectFailure(CastSpell(d.player1, card, useAlternativeCost = true))
    }

    test("when the alternative's condition fails there is no instant-speed cast at all") {
        val d = driver()
        val card = d.putCardInHand(d.player1, "Flash Alt Test Creature")
        d.passPriorityUntil(Step.BEGIN_COMBAT)
        d.giveMana(d.player1, Color.GREEN, 3)

        d.castsOf(card).shouldBeEmpty()
        d.castFree(card).error shouldNotBe null
    }

    test("an alternative cost without the rider keeps sorcery timing") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Forest")
        val card = d.putCardInHand(d.player1, "Sorcery Alt Test Creature")
        d.castsOf(card).any { it.actionType == "CastWithAlternativeCost" } shouldBe true

        d.passPriorityUntil(Step.BEGIN_COMBAT)
        d.castsOf(card).shouldBeEmpty()
        d.submitExpectFailure(
            CastSpell(d.player1, card, useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE)
        )
    }
})
