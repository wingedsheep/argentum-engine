package com.wingedsheep.engine.stack

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.BecomesTargetEvent
import com.wingedsheep.engine.core.CommitCrimeEvent
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.core.TargetsChosenEvent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.support.answerForcedPayments
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * An object or player that a change of targets makes a target of a spell or ability becomes its
 * target then (CR 115.7, 603.2e), so ward and every other becomes-target trigger sees a redirect.
 * A target that already was one, or is kept, doesn't become one again.
 */
class RetargetBecomesTargetTest : FunSpec({

    val warded = card("Warded Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))
    }
    val valiant = card("Valiant Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 4
        triggeredAbility {
            trigger = Triggers.self.becomesTarget(byYou = true, firstTimeEachTurn = true)
            effect = Effects.GainLife(1)
        }
    }
    val redirect = card("Test Redirect") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            target(TargetFilter.SpellOrAbilityOnStack)
            effect = Effects.ChangeTarget()
        }
    }
    val newTargets = card("Test New Targets") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            val spell = target(TargetFilter.SpellOnStack)
            effect = Effects.ChangeTriggeringObjectTargets(spell = spell)
        }
    }
    val lure = card("Test Lure") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 4
        keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))
        activatedAbility {
            cost = Costs.Free
            target(TargetFilter.SpellOrAbilityOnStack)
            effect = Effects.ChangeTarget(to = EffectTarget.Self)
        }
    }
    val pinger = card("Test Pinger") {
        manaCost = "{R}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Free
            val creature = target(TargetFilter.Creature)
            effect = Effects.DealDamage(1, creature)
        }
    }
    val chaos = card("Test Chaos") {
        manaCost = "{R}"
        typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.anyPlayer.putsSpellOrAbilityOnStack()
            effect = Effects.ReselectTargetRandomly()
        }
    }
    val twinBolt = card("Test Twin Bolt") {
        manaCost = "{R}"
        typeLine = "Instant"
        spell {
            val first = target(TargetFilter.Creature)
            val second = target(TargetFilter.Creature)
            effect = Effects.DealDamage(1, first) then Effects.DealDamage(1, second)
        }
    }
    val blink = card("Test Blink") {
        manaCost = "{W}"
        typeLine = "Instant"
        spell {
            val creature = target(TargetFilter.Creature)
            effect = Effects.Exile(creature) then Effects.PutOntoBattlefieldUnderYourControl(creature)
        }
    }

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(warded, valiant, redirect, newTargets, lure, pinger, chaos, twinBolt, blink))
        initMirrorMatch(deck = Deck.of("Island" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(name: String, color: Color, vararg targets: ChosenTarget): EntityId {
        val id = putCardInHand(player1, name)
        giveMana(player1, color, 1)
        castSpellWithTargets(player1, id, targets.toList()).error shouldBe null
        return id
    }

    fun becameTargets(result: ExecutionResult) = result.events.filterIsInstance<BecomesTargetEvent>()

    test("ward triggers when a spell is redirected to the creature, and counters it unless its controller pays") {
        val d = driver()
        val mine = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val bear = d.putCreatureOnBattlefield(d.player2, "Warded Bear")
        val bolt = d.cast("Lightning Bolt", Color.RED, ChosenTarget.Permanent(mine))
        d.cast("Test Redirect", Color.BLUE, ChosenTarget.Spell(bolt))

        d.bothPass()
        val result = d.submitCardSelection(d.player1, listOf(bear))

        val event = becameTargets(result).single()
        event.targetEntityId shouldBe bear
        event.sourceEntityId shouldBe bolt
        event.controllerId shouldBe d.player1
        event.sourceIsSpell shouldBe true
        withClue("changing a target is neither a crime nor choosing targets") {
            result.events.filterIsInstance<CommitCrimeEvent>().filter { it.sourceEntityId == bolt }.shouldBeEmpty()
            result.events.filterIsInstance<TargetsChosenEvent>().filter { it.stackObjectId == bolt }.shouldBeEmpty()
        }
        withClue("ward is on the stack above the Bolt") { d.stackSize shouldBe 2 }

        d.bothPass() // Player 1 has no mana for ward, so the Bolt is countered.
        d.answerForcedPayments()
        d.findPermanent(d.player2, "Warded Bear") shouldBe bear
        d.getGraveyard(d.player1) shouldContain bolt
        d.stackSize shouldBe 0
    }

    test("a fixed new target becomes the target too") {
        val d = driver()
        val mine = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val lureId = d.putCreatureOnBattlefield(d.player2, "Test Lure")
        val bolt = d.cast("Lightning Bolt", Color.RED, ChosenTarget.Permanent(mine))
        d.passPriority(d.player1)
        val ability = d.cardRegistry.requireCard("Test Lure").script.activatedAbilities.single().id
        d.submit(
            ActivateAbility(
                d.player2, lureId, ability, targets = listOf(ChosenTarget.Spell(bolt))
            )
        ).error shouldBe null

        d.passPriority(d.player2)
        val result = d.passPriority(d.player1)

        becameTargets(result).map { it.targetEntityId } shouldBe listOf(lureId)
        withClue("ward sees the spell its own creature redirected to itself") { d.stackSize shouldBe 2 }
    }

    test("new targets: only the slot that changed becomes a target, and keeping them all is silent") {
        val d = driver()
        val a = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
        val b = d.putCreatureOnBattlefield(d.player1, "Savannah Lions")
        val bear = d.putCreatureOnBattlefield(d.player2, "Warded Bear")
        val twin = d.cast("Test Twin Bolt", Color.RED, ChosenTarget.Permanent(a), ChosenTarget.Permanent(b))

        d.cast("Test New Targets", Color.BLUE, ChosenTarget.Spell(twin))
        d.bothPass()
        d.submitCardSelection(d.player1, listOf(a))
        becameTargets(d.submitCardSelection(d.player1, listOf(b))).shouldBeEmpty()
        d.stackSize shouldBe 1

        d.cast("Test New Targets", Color.BLUE, ChosenTarget.Spell(twin))
        d.bothPass()
        becameTargets(d.submitCardSelection(d.player1, listOf(a))).shouldBeEmpty()
        becameTargets(d.submitCardSelection(d.player1, listOf(bear))).map { it.targetEntityId } shouldBe listOf(bear)
    }

    test("a kept target that was blinked is neither targeted again nor made legal") {
        val d = driver()
        val bear = d.putCreatureOnBattlefield(d.player1, "Valiant Bear")
        d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        val bolt = d.cast("Lightning Bolt", Color.RED, ChosenTarget.Permanent(bear))
        d.cast("Test Blink", Color.WHITE, ChosenTarget.Permanent(bear))
        var guard = 0
        while (d.stackSize > 1 && guard++ < 10) d.bothPass()

        d.cast("Test New Targets", Color.BLUE, ChosenTarget.Spell(bolt))
        d.bothPass()
        d.state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        becameTargets(d.submitCardSelection(d.player1, listOf(bear))).shouldBeEmpty()

        d.bothPass()
        withClue("the Bolt still has only its old, illegal target, so 3 damage never lands") {
            d.state.getEntity(bear)
                ?.get<DamageComponent>() shouldBe null
        }
    }

    test("a redirect counts as the first time the creature is targeted this turn") {
        val d = driver()
        val courser = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        val bear = d.putCreatureOnBattlefield(d.player1, "Valiant Bear")
        val bolt = d.cast("Lightning Bolt", Color.RED, ChosenTarget.Permanent(courser))
        d.cast("Test Redirect", Color.BLUE, ChosenTarget.Spell(bolt))
        d.bothPass()
        d.submitCardSelection(d.player1, listOf(bear))
        d.bothPass()
        d.assertLifeTotal(d.player1, 21)

        val second = d.cast("Lightning Bolt", Color.RED, ChosenTarget.Permanent(bear))
        withClue("already targeted this turn, by the redirected Bolt") { d.getTopOfStack() shouldBe second }
    }

    test("a random reselection announces a new target, and stays silent when it lands on the old one") {
        var moved = false
        var stayed = false
        repeat(40) {
            if (moved && stayed) return@repeat
            val d = driver()
            d.putPermanentOnBattlefield(d.player1, "Test Chaos")
            val a = d.putCreatureOnBattlefield(d.player1, "Centaur Courser")
            d.cast("Lightning Bolt", Color.RED, ChosenTarget.Permanent(a))
            val events = becameTargets(d.bothPass())
            if (events.isEmpty()) stayed = true else {
                moved = true
                events shouldHaveSize 1
                (events.single().targetEntityId == a) shouldBe false
            }
        }
        withClue("both outcomes were seen") { (moved && stayed) shouldBe true }
    }

    test("a random reselection that lands on the creature after it was blinked targets a new object") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Test Chaos")
        val bear = d.putCreatureOnBattlefield(d.player1, "Valiant Bear") // the only legal target
        d.cast("Test Blink", Color.WHITE, ChosenTarget.Permanent(bear))
        d.cast("Test Blink", Color.WHITE, ChosenTarget.Permanent(bear))

        // Stack, from the top: the second Blink's reselection, Valiant or the second Blink, then
        // the first Blink's reselection. Only that last one meets a new object.
        val announced = mutableListOf<Int>()
        var guard = 0
        while (d.stackSize > 0 && guard++ < 12) {
            val size = d.stackSize
            if (becameTargets(d.bothPass()).any { it.targetEntityId == bear }) announced += size
        }
        announced shouldHaveSize 1
    }

    test("a redirected ability targets as an ability, not as a spell") {
        val d = driver()
        val pinger = d.putCreatureOnBattlefield(d.player1, "Test Pinger")
        val courser = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        val bear = d.putCreatureOnBattlefield(d.player2, "Warded Bear")
        d.submit(
            ActivateAbility(
                d.player1, pinger, d.cardRegistry.requireCard("Test Pinger").script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Permanent(courser))
            )
        ).error shouldBe null
        val ability = d.getTopOfStack()!!
        d.cast("Test Redirect", Color.BLUE, ChosenTarget.Spell(ability))
        d.bothPass()

        val event = becameTargets(d.submitCardSelection(d.player1, listOf(bear))).single()
        event.targetEntityId shouldBe bear
        event.sourceEntityId shouldBe ability
        event.sourceIsSpell shouldBe false
    }

    test("a blinked target chosen again for another slot becomes a target as the new object") {
        val d = driver()
        val lureId = d.putCreatureOnBattlefield(d.player1, "Test Lure")
        val courser = d.putCreatureOnBattlefield(d.player2, "Centaur Courser")
        val twin = d.cast("Test Twin Bolt", Color.RED, ChosenTarget.Permanent(lureId), ChosenTarget.Permanent(courser))
        d.cast("Test Blink", Color.WHITE, ChosenTarget.Permanent(lureId))
        d.bothPass()

        d.submit(
            ActivateAbility(
                d.player1, lureId, d.cardRegistry.requireCard("Test Lure").script.activatedAbilities.single().id,
                targets = listOf(ChosenTarget.Spell(twin))
            )
        ).error shouldBe null
        becameTargets(d.bothPass()).map { it.targetEntityId } shouldBe listOf(lureId)

        d.bothPass()
        withClue("the redirected slot names the returned creature, so its damage lands") {
            (d.state.getEntity(lureId)?.get<DamageComponent>() != null) shouldBe true
        }
        d.state.getEntity(courser)?.get<DamageComponent>() shouldBe null
    }
})
