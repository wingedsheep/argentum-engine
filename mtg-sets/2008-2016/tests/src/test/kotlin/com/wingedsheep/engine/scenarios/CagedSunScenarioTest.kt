package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.legalactions.EnumerationMode
import com.wingedsheep.engine.legalactions.LegalActionEnumerator
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.nph.cards.CagedSun
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.TimingRule
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Caged Sun (NPH #132) — "As this artifact enters, choose a color. Creatures you control of the
 * chosen color get +1/+1. Whenever a land's ability causes you to add one or more mana of the
 * chosen color, add an additional one mana of that color."
 *
 * Proves the `TappedForManaType.CHOSEN_COLOR` gate on `AdditionalManaOnSourceTap` on both mana
 * paths — a manual land tap and the auto-pay solver — plus the chosen-color anthem.
 */
class CagedSunScenarioTest : FunSpec({

    // A land whose one ability adds two colors, the chosen one second (Azorius Chancery's shape).
    val bounceLand = card("Test Chancery") {
        typeLine = "Land"
        activatedAbility {
            cost = AbilityCost.Tap
            effect = Effects.AddMana(Color.BLUE) then Effects.AddMana(Color.WHITE)
            manaAbility = true
            timing = TimingRule.ManaAbility
        }
    }

    fun createDriver(): GameTestDriver {
        val driver = GameTestDriver()
        driver.registerCards(TestCards.all + listOf(CagedSun, bounceLand))
        return driver
    }

    /**
     * Put Caged Sun onto [player]'s battlefield having chosen [color]. The choice is written
     * straight to `CastChoicesComponent`, where `EntersWithChoice(COLOR)` records it — that entry
     * choice is proven by every chosen-color card (Heraldic Banner's test casts one).
     */
    fun GameTestDriver.cagedSun(player: EntityId, color: Color): EntityId {
        val sun = putPermanentOnBattlefield(player, "Caged Sun")
        replaceState(state.updateEntity(sun) {
            it.with(CastChoicesComponent(chosen = mapOf(ChoiceSlot.COLOR to ChoiceValue.ColorChoice(color))))
        })
        return sun
    }

    fun GameTestDriver.tapForMana(player: EntityId, land: EntityId) {
        val ability = LegalActionEnumerator.create(cardRegistry)
            .enumerate(state, player, EnumerationMode.FULL)
            .mapNotNull { it.action as? ActivateAbility }
            .first { it.sourceId == land }
        submit(ability).outcome shouldBe Outcome.Done
    }

    fun GameTestDriver.pool(player: EntityId) = state.getEntity(player)?.get<ManaPoolComponent>()

    test("a land tapped for the chosen color adds an additional mana of that color") {
        val d = createDriver()
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        val you = d.activePlayer!!
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        d.cagedSun(you, Color.WHITE)
        val plains = d.putPermanentOnBattlefield(you, "Plains")
        d.tapForMana(you, plains)

        d.pool(you)?.white shouldBe 2
    }

    test("an ability adding several colors fires when the chosen color is among them") {
        val d = createDriver()
        d.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        val you = d.activePlayer!!
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        d.cagedSun(you, Color.WHITE)
        val chancery = d.putPermanentOnBattlefield(you, "Test Chancery")
        d.tapForMana(you, chancery)

        val pool = d.pool(you)
        pool?.blue shouldBe 1
        pool?.white shouldBe 2
    }

    test("a land tapped for another color gets no bonus") {
        val d = createDriver()
        d.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        val you = d.activePlayer!!
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        d.cagedSun(you, Color.WHITE)
        val island = d.putPermanentOnBattlefield(you, "Island")
        d.tapForMana(you, island)

        val pool = d.pool(you)
        pool?.blue shouldBe 1
        pool?.white shouldBe 0
    }

    test("only its controller's lands are boosted") {
        val d = createDriver()
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        val you = d.activePlayer!!
        val opponent = d.getOpponent(you)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        d.cagedSun(opponent, Color.WHITE)
        val plains = d.putPermanentOnBattlefield(you, "Plains")
        d.tapForMana(you, plains)

        d.pool(you)?.white shouldBe 1
    }

    test("auto-pay counts the bonus: three Plains pay a {6} spell") {
        val d = createDriver()
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        val you = d.activePlayer!!
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        d.cagedSun(you, Color.WHITE)
        repeat(3) { d.putPermanentOnBattlefield(you, "Plains") }
        val second = d.putCardInHand(you, "Caged Sun")

        d.castSpell(you, second).error shouldBe null
        d.state.stack.contains(second) shouldBe true
    }

    test("auto-pay predicts no bonus for an off-color land") {
        val d = createDriver()
        d.initMirrorMatch(deck = Deck.of("Island" to 40), startingLife = 20)
        val you = d.activePlayer!!
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        d.cagedSun(you, Color.WHITE)
        repeat(3) { d.putPermanentOnBattlefield(you, "Island") }
        val second = d.putCardInHand(you, "Caged Sun")

        (d.castSpell(you, second).error != null) shouldBe true
    }

    test("creatures you control of the chosen color get +1/+1") {
        val d = createDriver()
        d.initMirrorMatch(deck = Deck.of("Plains" to 40), startingLife = 20)
        val you = d.activePlayer!!
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)

        d.cagedSun(you, Color.WHITE)
        val lions = d.putCreatureOnBattlefield(you, "Savannah Lions")
        val courser = d.putCreatureOnBattlefield(you, "Centaur Courser")

        // Savannah Lions (white 1/1) is boosted; Centaur Courser (green 3/3) is off-color.
        d.state.projectedState.getPower(lions) shouldBe 2
        d.state.projectedState.getToughness(lions) shouldBe 2
        d.state.projectedState.getPower(courser) shouldBe 3
    }
})
