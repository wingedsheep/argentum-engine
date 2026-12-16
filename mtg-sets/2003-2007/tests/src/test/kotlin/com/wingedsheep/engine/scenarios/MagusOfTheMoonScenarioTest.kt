package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.fut.cards.MagusOfTheMoon
import com.wingedsheep.mtg.sets.definitions.m12.cards.TurnToFrog
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.CardScript
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AbilityId
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.shouldBe

/**
 * Magus of the Moon (FUT #101): Blood Moon on a creature. The card-specific interaction is its
 * ruling that the Magus keeps turning nonbasic lands into Mountains even after it loses all its
 * abilities — the land-type change applies in the type-changing layer, before the ability-removing
 * one (CR 613.1d / 613.1f).
 */
class MagusOfTheMoonScenarioTest : FunSpec({

    val tropicalIsland = CardDefinition(
        name = "Tropical Island",
        manaCost = ManaCost.ZERO,
        typeLine = TypeLine(
            cardTypes = setOf(CardType.LAND),
            subtypes = setOf(Subtype("Island"), Subtype("Forest")),
        ),
        script = CardScript(),
    )

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(MagusOfTheMoon, TurnToFrog, tropicalIsland))
        initMirrorMatch(deck = Deck.of("Forest" to 40), skipMulligans = true)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("nonbasic lands are Mountains that tap for red; basics are untouched") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.state.getOpponents(me).single()
        d.putCreatureOnBattlefield(me, "Magus of the Moon")
        val tropical = d.putLandOnBattlefield(opponent, "Tropical Island")
        val forest = d.putLandOnBattlefield(me, "Forest")

        d.state.projectedState.getSubtypes(tropical) shouldBe setOf("Mountain")
        d.state.projectedState.getSubtypes(forest) shouldBe setOf("Forest")

        val mine = d.putLandOnBattlefield(me, "Tropical Island")
        d.submitSuccess(ActivateAbility(me, mine, AbilityId.intrinsicMana('R')))
        val pool = d.state.getEntity(me)?.get<ManaPoolComponent>() ?: ManaPoolComponent()
        pool.red shouldBe 1
    }

    test("keeps turning nonbasic lands into Mountains after it loses all abilities") {
        val d = driver()
        val me = d.activePlayer!!
        val magus = d.putCreatureOnBattlefield(me, "Magus of the Moon")
        val tropical = d.putLandOnBattlefield(me, "Tropical Island")

        val frog = d.putCardInHand(me, "Turn to Frog")
        d.giveMana(me, Color.BLUE, 2)
        d.submit(
            CastSpell(me, frog, listOf(ChosenTarget.Permanent(magus)), paymentStrategy = PaymentStrategy.FromPool)
        ).error shouldBe null
        d.bothPass()

        d.state.projectedState.hasLostAllAbilities(magus).shouldBeTrue()
        d.state.projectedState.getSubtypes(tropical) shouldBe setOf("Mountain")
    }
})
