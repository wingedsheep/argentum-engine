package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * [com.wingedsheep.sdk.scripting.effects.MakeSpellUncounterableEffect] — "target spell can't be
 * countered" on a spell already on the stack (Vexing Shusher).
 *
 * The protection belongs to the stack object: it stops every later counter attempt while the spell
 * stays there, and a copy of the spell (a new object, whose copiable values don't include the effect)
 * is unprotected.
 */
class MakeSpellUncounterableTest : FunSpec({

    val shushingStone = card("Shushing Stone") {
        typeLine = "Artifact"
        activatedAbility {
            cost = Costs.Mana(ManaCost.parse("{R}"))
            val spell = target(TargetFilter.SpellOnStack)
            effect = Effects.MakeSpellUncounterable(spell)
        }
    }
    val shushId = shushingStone.activatedAbilities.single().id

    val quietStudy = card("Quiet Study") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell { effect = Effects.DrawCards(1) }
    }

    val echo = card("Test Echo") {
        manaCost = "{U}"
        typeLine = "Instant"
        spell {
            val spell = target(TargetFilter.SpellOnStack)
            effect = Effects.CopyTargetSpell(spell)
        }
    }

    fun driver(): Triple<GameTestDriver, EntityId, EntityId> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(shushingStone, quietStudy, echo))
        d.initMirrorMatch(deck = Deck.of("Island" to 40))
        val active = d.activePlayer!!
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return Triple(d, active, d.getOpponent(active))
    }

    fun GameTestDriver.counter(player: EntityId, card: EntityId, spell: EntityId) {
        giveMana(player, Color.BLUE, 2)
        submit(CastSpell(player, card, listOf(ChosenTarget.Spell(spell)), paymentStrategy = PaymentStrategy.FromPool))
            .outcome shouldBe Outcome.Done
    }

    fun GameTestDriver.shush(player: EntityId, stone: EntityId, spell: EntityId) {
        giveMana(player, Color.RED, 1)
        submit(ActivateAbility(player, stone, shushId, listOf(ChosenTarget.Spell(spell)))).outcome shouldBe Outcome.Done
    }

    test("a spell made uncounterable survives a counterspell cast before or after the ability resolves") {
        val (d, active, opponent) = driver()
        val stone = d.putPermanentOnBattlefield(active, "Shushing Stone")
        val study = d.putCardInHand(active, "Quiet Study")
        val counter1 = d.putCardInHand(opponent, "Counterspell")
        val counter2 = d.putCardInHand(opponent, "Counterspell")

        d.giveMana(active, Color.BLUE, 1)
        d.castSpell(active, study)
        val studyOnStack = d.getTopOfStack()!!
        d.passPriority(active)
        d.counter(opponent, counter1, studyOnStack)
        d.passPriority(opponent)
        d.shush(active, stone, studyOnStack)
        d.bothPass() // the ability resolves
        d.bothPass() // the first Counterspell resolves and does nothing
        d.stackSize shouldBe 1
        d.getTopOfStackName() shouldBe "Quiet Study"

        // A second counter, cast after the ability resolved, is stopped too.
        d.passPriority(active)
        d.counter(opponent, counter2, studyOnStack)
        d.bothPass()
        d.stackSize shouldBe 1
        d.getTopOfStackName() shouldBe "Quiet Study"
    }

    test("a copy of the protected spell is a new object and can be countered") {
        val (d, active, opponent) = driver()
        val stone = d.putPermanentOnBattlefield(active, "Shushing Stone")
        val study = d.putCardInHand(active, "Quiet Study")
        val echoCard = d.putCardInHand(active, "Test Echo")
        val counter = d.putCardInHand(opponent, "Counterspell")

        d.giveMana(active, Color.BLUE, 1)
        d.castSpell(active, study)
        val studyOnStack = d.getTopOfStack()!!
        d.shush(active, stone, studyOnStack)
        d.bothPass() // the ability resolves
        d.state.getEntity(studyOnStack)!!.get<SpellOnStackComponent>()!!.grantedCantBeCountered shouldBe true

        d.giveMana(active, Color.BLUE, 1)
        d.castSpellWithTargets(active, echoCard, listOf(ChosenTarget.Spell(studyOnStack)))
        d.bothPass() // Test Echo resolves: a copy of Quiet Study goes on the stack
        val copy = d.getTopOfStack()!!
        (copy != studyOnStack) shouldBe true
        d.state.getEntity(copy)!!.get<SpellOnStackComponent>()!!.grantedCantBeCountered shouldBe false

        d.passPriority(active)
        d.counter(opponent, counter, copy)
        d.bothPass()
        d.stackSize shouldBe 1
        d.getTopOfStack() shouldBe studyOnStack
    }
})
