package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.SuspendedComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.Delay
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.KeywordAbility
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Delay — {1}{U} Instant (Future Sight).
 *
 * "Counter target spell. If the spell is countered this way, exile it with three time counters on
 * it instead of putting it into its owner's graveyard. If it doesn't have suspend, it gains suspend."
 */
class DelayScenarioTest : FunSpec({

    val unstoppableBolt = TestCards.LightningBolt.copy(
        name = "Unstoppable Bolt",
        script = TestCards.LightningBolt.script.copy(cantBeCountered = true),
    )
    val morphling = card("Test Morph") {
        manaCost = "{4}{G}"
        typeLine = "Creature — Beast"
        power = 4
        toughness = 4
        keywordAbility(KeywordAbility.morph("{G}"))
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(Delay, unstoppableBolt, morphling))
        initMirrorMatch(deck = Deck.of("Island" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.timeCounters(id: EntityId) =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.TIME) ?: 0

    fun GameTestDriver.delay(caster: EntityId, spell: EntityId) {
        val delay = putCardInHand(caster, "Delay")
        giveMana(caster, Color.BLUE, 2)
        castSpellWithTargets(caster, delay, listOf(ChosenTarget.Spell(spell))).outcome shouldBe Outcome.Done
        bothPass()
    }

    test("an opponent's creature is suspended for its owner, who casts it with haste") {
        val d = driver()
        val owner = d.activePlayer!!
        val opponent = d.getOpponent(owner)
        val bears = d.putCardInHand(owner, "Grizzly Bears")
        d.giveMana(owner, Color.GREEN, 2)
        d.castSpell(owner, bears).outcome shouldBe Outcome.Done
        d.passPriority(owner)
        d.delay(opponent, bears)

        d.getExile(owner).contains(bears) shouldBe true
        d.timeCounters(bears) shouldBe 3
        d.state.getEntity(bears)?.has<SuspendedComponent>() shouldBe true

        repeat(3) {
            do {
                d.passPriorityUntil(Step.PRECOMBAT_MAIN)
                d.passPriorityUntil(Step.UPKEEP)
            } while (d.activePlayer != owner)
            d.bothPass()
        }
        d.timeCounters(bears) shouldBe 0
        d.bothPass() // the cast trigger
        d.submitYesNo(owner, true)
        d.bothPass()

        d.findPermanent(owner, "Grizzly Bears") shouldBe bears
        d.state.projectedState.hasKeyword(bears, Keyword.HASTE) shouldBe true
    }

    test("a spell that can't be countered resolves and is not suspended") {
        val d = driver()
        val caster = d.activePlayer!!
        val opponent = d.getOpponent(caster)
        val bolt = d.putCardInHand(caster, "Unstoppable Bolt")
        d.giveMana(caster, Color.RED, 1)
        d.castSpell(caster, bolt, listOf(opponent)).outcome shouldBe Outcome.Done
        d.passPriority(caster)
        d.delay(opponent, bolt)

        d.state.stack.contains(bolt) shouldBe true
        d.timeCounters(bolt) shouldBe 0
        d.state.getEntity(bolt)?.has<SuspendedComponent>() shouldBe false
        d.bothPass()
        d.getLifeTotal(opponent) shouldBe 17
        d.getGraveyard(caster).contains(bolt) shouldBe true
    }

    test("a face-down spell is exiled face up") {
        val d = driver()
        val owner = d.activePlayer!!
        val opponent = d.getOpponent(owner)
        val morph = d.putCardInHand(owner, "Test Morph")
        d.giveColorlessMana(owner, 3)
        d.submit(CastSpell(owner, morph, castFaceDown = true)).outcome shouldBe Outcome.Done
        d.passPriority(owner)
        d.delay(opponent, morph)

        d.getExile(owner).contains(morph) shouldBe true
        d.timeCounters(morph) shouldBe 3
        d.state.getEntity(morph)?.has<FaceDownComponent>() shouldBe false
    }
})
