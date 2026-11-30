package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe

/**
 * Feature test for granting an "enters with counters" replacement to a permanent spell on the
 * stack: `GrantReplacementEffect(EntersWithCounters(selfOnly), EffectTarget.TriggeringEntity)` from a
 * cast trigger — "whenever you cast a Vampire creature spell, it gains bloodthirst 2" (Bloodlord of
 * Vaasgoth's shape).
 *
 * The grant is recorded on the spell, not in `GameState.grantedReplacementEffects`, and the
 * permanent the spell becomes applies it as its own enters-with replacement (CR 400.7a): its
 * condition is judged as the permanent enters, it survives the granting source leaving, and it
 * stacks with a printed instance (CR 702.54c).
 */
class GrantedEntryReplacementOnSpellTest : FunSpec({

    val bloodcaller = card("Test Bloodcaller") {
        manaCost = "{3}{B}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        oracleText = "Whenever you cast a Vampire creature spell, it gains bloodthirst 2."
        triggeredAbility {
            trigger = Triggers.you.casts(GameObjectFilter.Creature.withSubtype(Subtype.VAMPIRE))
            effect = Effects.GrantReplacementEffect(
                Patterns.Mechanic.bloodthirst(2), EffectTarget.TriggeringEntity, Duration.Permanent
            )
        }
    }

    val plainVampire = card("Test Plain Vampire") {
        manaCost = "{B}"
        typeLine = "Creature — Vampire"
        power = 1
        toughness = 1
    }

    val thirstyVampire = card("Test Thirsty Vampire") {
        manaCost = "{B}"
        typeLine = "Creature — Vampire"
        power = 1
        toughness = 1
        oracleText = "Bloodthirst 1"
        replacementEffect(Patterns.Mechanic.bloodthirst(1))
    }

    data class Setup(val driver: GameTestDriver, val me: EntityId, val opponent: EntityId)

    fun setup(): Setup {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(bloodcaller, plainVampire, thirstyVampire))
        driver.initMirrorMatch(deck = Deck.of("Swamp" to 40), startingLife = 20)
        val me = driver.activePlayer!!
        driver.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Setup(driver, me, driver.getOpponent(me))
    }

    fun GameTestDriver.plusOnes(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    fun GameTestDriver.named(name: String) = state.getBattlefield()
        .single { state.getEntity(it)?.get<CardComponent>()?.name == name }

    /** Cast [name] and resolve only the cast trigger, leaving the spell on the stack. */
    fun GameTestDriver.castAndResolveTrigger(me: EntityId, name: String) {
        val spell = putCardInHand(me, name)
        giveMana(me, Color.BLACK, 1)
        castSpell(me, spell).error shouldBe null
        state.stack.size shouldBe 2
        bothPass()
        state.stack.size shouldBe 1
    }

    fun GameTestDriver.boltOpponent(me: EntityId, opponent: EntityId) {
        val bolt = putCardInHand(me, "Lightning Bolt")
        giveMana(me, Color.RED, 1)
        castSpell(me, bolt, listOf(opponent)).error shouldBe null
        bothPass()
    }

    test("the condition is judged as the permanent enters, and the grant outlives its source") {
        val (driver, me, opponent) = setup()
        val caller = driver.putCreatureOnBattlefield(me, "Test Bloodcaller")
        driver.castAndResolveTrigger(me, "Test Plain Vampire")

        // No damage yet when the trigger resolved; the source then leaves before the spell resolves.
        driver.moveToGraveyard(caller)
        driver.boltOpponent(me, opponent)
        driver.bothPass()

        driver.plusOnes(driver.named("Test Plain Vampire")) shouldBe 2
        driver.state.grantedReplacementEffects.shouldBeEmpty()
    }

    test("no opponent dealt damage — the granted bloodthirst adds nothing") {
        val (driver, me) = setup()
        driver.putCreatureOnBattlefield(me, "Test Bloodcaller")
        driver.castAndResolveTrigger(me, "Test Plain Vampire")
        driver.bothPass()

        driver.plusOnes(driver.named("Test Plain Vampire")) shouldBe 0
    }

    test("a granted instance and a printed one each apply") {
        val (driver, me, opponent) = setup()
        driver.putCreatureOnBattlefield(me, "Test Bloodcaller")
        driver.boltOpponent(me, opponent)
        driver.castAndResolveTrigger(me, "Test Thirsty Vampire")
        driver.bothPass()

        driver.plusOnes(driver.named("Test Thirsty Vampire")) shouldBe 3
    }
})
