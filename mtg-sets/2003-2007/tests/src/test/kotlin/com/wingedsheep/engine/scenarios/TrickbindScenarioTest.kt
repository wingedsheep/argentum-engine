package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Trickbind
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Trickbind — {1}{U} Instant, Split second.
 * "Counter target activated or triggered ability. If a permanent's ability is countered this way,
 * activated abilities of that permanent can't be activated this turn."
 *
 * Rulings (2006-09-25): every activated ability of that permanent is locked for the rest of the
 * turn, its mana abilities included; its triggered and static abilities are unaffected.
 */
class TrickbindScenarioTest : FunSpec({

    // "{0}: +1/+1 until end of turn", "{T}: Add {G}", and an ETB "gain 3 life" trigger.
    val Tinkerer = card("Trickbind Test Tinkerer") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Elf"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Free
            effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
        }
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.AddMana(Color.GREEN)
            manaAbility = true
            timing = TimingRule.ManaAbility
        }
        triggeredAbility {
            trigger = Triggers.self.enters()
            effect = Effects.GainLife(3)
        }
    }

    // "Sacrifice this creature: You gain 2 life." — its source is gone once the ability is on the stack.
    val Martyr = card("Trickbind Test Martyr") {
        manaCost = "{W}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.SacrificeSelf
            effect = Effects.GainLife(2)
        }
    }

    val pump = Tinkerer.activatedAbilities[0].id
    val mana = Tinkerer.activatedAbilities[1].id

    fun createDriver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(Trickbind, Tinkerer, Martyr))
        initMirrorMatch(deck = Deck.of("Island" to 20, "Forest" to 20), startingLife = 20)
    }

    fun GameTestDriver.canActivate(player: EntityId, source: EntityId): Boolean =
        legalActions(player).any { (it.action as? ActivateAbility)?.sourceId == source }

    /** [activator] passes priority to [caster], who casts Trickbind on the ability on top of the stack. */
    fun GameTestDriver.trickbindTopOfStack(caster: EntityId, activator: EntityId) {
        val ability = getTopOfStack()!!
        passPriority(activator)
        val trickbind = putCardInHand(caster, "Trickbind")
        giveMana(caster, Color.BLUE, 2)
        castSpellWithTargets(caster, trickbind, listOf(ChosenTarget.Spell(ability))).outcome shouldBe Outcome.Done
        bothPass()
    }

    test("countering an activated ability locks every activated ability of that permanent, mana abilities too") {
        val driver = createDriver()
        val activator = driver.activePlayer!!
        val caster = driver.getOpponent(activator)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val tinkerer = driver.putCreatureOnBattlefield(activator, "Trickbind Test Tinkerer")
        driver.removeSummoningSickness(tinkerer)

        driver.submit(ActivateAbility(activator, tinkerer, pump)).outcome shouldBe Outcome.Done
        driver.trickbindTopOfStack(caster, activator)

        driver.stackSize shouldBe 0
        driver.state.projectedState.getPower(tinkerer) shouldBe 1 // the pump was countered
        driver.canActivate(activator, tinkerer) shouldBe false
        driver.submit(ActivateAbility(activator, tinkerer, mana)).outcome.shouldBeInstanceOf<Outcome.Rejected>()
        driver.submit(ActivateAbility(activator, tinkerer, pump)).outcome.shouldBeInstanceOf<Outcome.Rejected>()
    }

    test("the lock ends with the turn") {
        val driver = createDriver()
        val activator = driver.activePlayer!!
        val caster = driver.getOpponent(activator)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val tinkerer = driver.putCreatureOnBattlefield(activator, "Trickbind Test Tinkerer")
        driver.removeSummoningSickness(tinkerer)

        driver.submit(ActivateAbility(activator, tinkerer, pump))
        driver.trickbindTopOfStack(caster, activator)
        driver.canActivate(activator, tinkerer) shouldBe false

        driver.passPriorityUntil(Step.PRECOMBAT_MAIN, activePlayer = caster)
        driver.canActivate(activator, tinkerer) shouldBe true
    }

    test("countering a triggered ability of a permanent locks that permanent's activated abilities") {
        val driver = createDriver()
        val activator = driver.activePlayer!!
        val caster = driver.getOpponent(activator)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)

        val tinkerer = driver.putCardInHand(activator, "Trickbind Test Tinkerer")
        driver.giveMana(activator, Color.GREEN, 2)
        driver.castSpell(activator, tinkerer).outcome shouldBe Outcome.Done
        driver.bothPass() // the creature resolves; its ETB trigger goes on the stack
        driver.stackSize shouldBe 1

        driver.trickbindTopOfStack(caster, activator)

        driver.stackSize shouldBe 0
        driver.getLifeTotal(activator) shouldBe 20 // the life gain was countered
        driver.removeSummoningSickness(tinkerer)
        driver.canActivate(activator, tinkerer) shouldBe false
    }

    test("an ability whose source is no longer a permanent is countered and locks nothing") {
        val driver = createDriver()
        val activator = driver.activePlayer!!
        val caster = driver.getOpponent(activator)
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val martyr = driver.putCreatureOnBattlefield(activator, "Trickbind Test Martyr")
        val tinkerer = driver.putCreatureOnBattlefield(activator, "Trickbind Test Tinkerer")
        driver.removeSummoningSickness(tinkerer)

        driver.submit(ActivateAbility(activator, martyr, Martyr.activatedAbilities[0].id)).outcome shouldBe Outcome.Done
        driver.trickbindTopOfStack(caster, activator)

        driver.stackSize shouldBe 0
        driver.getLifeTotal(activator) shouldBe 20 // still countered
        driver.findPermanent(activator, "Trickbind Test Martyr") shouldBe null
        // No activation lock was created for the departed source.
        driver.state.grantedStaticAbilities.none { it.ability is PreventActivatedAbilities } shouldBe true
        // Nothing else is locked.
        driver.canActivate(activator, tinkerer) shouldBe true
    }
})
