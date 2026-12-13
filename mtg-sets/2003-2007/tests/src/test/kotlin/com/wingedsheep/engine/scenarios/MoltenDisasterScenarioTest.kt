package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.mechanics.SplitSecond
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.MoltenDisaster
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Molten Disaster (FUT #102) — "Kicker {R}. If this spell was kicked, it has split second. Molten
 * Disaster deals X damage to each creature without flying and each player."
 */
class MoltenDisasterScenarioTest : FunSpec({

    // "Whenever you cast a spell, copy it" — a triggered copy, so split second doesn't stop it.
    val echoChamber = card("Spell Echo Chamber") {
        manaCost = "{R}"
        typeLine = "Enchantment"
        oracleText = "Whenever you cast a spell, copy it."
        triggeredAbility {
            trigger = Triggers.you.casts()
            effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity)
        }
    }

    val drakeling = card("Test Drakeling") {
        manaCost = "{1}{U}"
        typeLine = "Creature — Drake"
        power = 1
        toughness = 1
        oracleText = "Flying"
        keywords(Keyword.FLYING)
    }

    fun setup(): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(MoltenDisaster, echoChamber, drakeling))
        d.initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingLife = 20)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val me = d.activePlayer!!
        return Triple(d, me, d.getOpponent(me))
    }

    fun GameTestDriver.castDisaster(me: EntityId, x: Int, kicked: Boolean) {
        val spell = putCardInHand(me, "Molten Disaster")
        giveMana(me, Color.RED, x + if (kicked) 3 else 2)
        submit(
            CastSpell(me, spell, xValue = x, declaredCostSlot = if (kicked) ChoiceSlot.KICKED else null)
        ).error shouldBe null
    }

    fun GameTestDriver.locked() = SplitSecond.isLocked(state, cardRegistry, services.conditionEvaluator)

    fun GameTestDriver.spellOffers(player: EntityId) = legalActions(player).filter { it.action is CastSpell }

    test("kicked: it has split second, so nobody can respond with a spell") {
        val (d, me, opponent) = setup()
        val bolt = d.putCardInHand(opponent, "Lightning Bolt")
        d.giveMana(opponent, Color.RED, 1)

        d.castDisaster(me, x = 2, kicked = true)
        d.locked() shouldBe true
        d.passPriority(me)
        d.spellOffers(opponent).shouldBeEmpty()
        d.castSpell(opponent, bolt, listOf(me)).error shouldNotBe null

        d.passPriority(opponent)
        d.locked() shouldBe false
        d.assertLifeTotal(me, 18)
        d.assertLifeTotal(opponent, 18)
    }

    test("not kicked: no split second, so the opponent can respond") {
        val (d, me, opponent) = setup()
        val bolt = d.putCardInHand(opponent, "Lightning Bolt")
        d.giveMana(opponent, Color.RED, 1)

        d.castDisaster(me, x = 2, kicked = false)
        d.locked() shouldBe false
        d.passPriority(me)
        d.spellOffers(opponent).shouldNotBeEmpty()
        d.castSpell(opponent, bolt, listOf(me)).error shouldBe null
    }

    test("a copy of a kicked Molten Disaster is kicked, so it has split second too") {
        val (d, me, _) = setup()
        d.putPermanentOnBattlefield(me, "Spell Echo Chamber")

        d.castDisaster(me, x = 1, kicked = true)
        d.bothPass() // the copy trigger resolves
        d.assertStackSize(2)
        val original = d.state.stack.first()
        // Judge the copy alone.
        d.replaceState(d.state.copy(stack = d.state.stack - original))
        d.state.stack.mapNotNull { d.state.getEntity(it)?.get<CardComponent>()?.name } shouldBe listOf("Molten Disaster")
        d.locked() shouldBe true
    }

    test("deals X damage to each creature without flying and each player") {
        val (d, me, opponent) = setup()
        val courser = d.putCreatureOnBattlefield(opponent, "Centaur Courser")
        val drake = d.putCreatureOnBattlefield(opponent, "Test Drakeling")

        d.castDisaster(me, x = 3, kicked = false)
        d.bothPass()

        (courser in d.state.getBattlefield()) shouldBe false
        (drake in d.state.getBattlefield()) shouldBe true
        d.assertLifeTotal(me, 17)
        d.assertLifeTotal(opponent, 17)
    }
})
