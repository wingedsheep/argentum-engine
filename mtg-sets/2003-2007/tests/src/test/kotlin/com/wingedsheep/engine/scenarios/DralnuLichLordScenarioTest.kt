package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.tsp.cards.DralnuLichLord
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Dralnu, Lich Lord (TSP 237) — "If damage would be dealt to Dralnu, sacrifice that many permanents
 * instead. {T}: Target instant or sorcery card in your graveyard gains flashback until end of turn.
 * The flashback cost is equal to its mana cost."
 */
class DralnuLichLordScenarioTest : FunSpec({

    val flashbackAbility = DralnuLichLord.activatedAbilities.single().id

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + DralnuLichLord)
        initMirrorMatch(deck = Deck.of("Mountain" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    test("a Lightning Bolt to Dralnu makes its controller sacrifice three permanents instead") {
        val d = driver()
        val dralnu = d.putCreatureOnBattlefield(d.player2, "Dralnu, Lich Lord")
        val lands = List(4) { d.putPermanentOnBattlefield(d.player2, "Mountain") }

        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, d.putCardInHand(d.player1, "Lightning Bolt"), listOf(dralnu)).error shouldBe null
        d.bothPass()

        val decision = d.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>()
        decision.playerId shouldBe d.player2
        d.submitCardSelection(d.player2, lands.take(3)).error shouldBe null

        d.findPermanent(d.player2, "Dralnu, Lich Lord") shouldBe dralnu
        (d.state.getEntity(dralnu)?.get<DamageComponent>()?.amount ?: 0) shouldBe 0
        d.getGraveyardCardNames(d.player2) shouldContainExactlyInAnyOrder List(3) { "Mountain" }
    }

    test("tapping gives an instant in your graveyard flashback equal to its mana cost") {
        val d = driver()
        val me = d.player1
        val opp = d.player2
        val dralnu = d.putCreatureOnBattlefield(me, "Dralnu, Lich Lord")
        d.removeSummoningSickness(dralnu)
        val bolt = d.putCardInGraveyard(me, "Lightning Bolt")

        d.submit(
            ActivateAbility(me, dralnu, flashbackAbility, targets = listOf(ChosenTarget.Card(bolt, me, Zone.GRAVEYARD)))
        ).error shouldBe null
        d.bothPass()

        d.giveMana(me, Color.RED, 1)
        d.submit(
            CastSpell(
                me, bolt,
                targets = listOf(ChosenTarget.Player(opp)),
                useAlternativeCost = true,
                alternativeCostType = AlternativeCostType.FLASHBACK,
                paymentStrategy = PaymentStrategy.FromPool
            )
        ).outcome shouldBe Outcome.Done
        d.bothPass()

        d.getLifeTotal(opp) shouldBe 17
        d.getExile(me).contains(bolt) shouldBe true
        // The flashback cost was its mana cost, {R}: the one red given was spent on it.
        (d.state.getEntity(me)?.get<ManaPoolComponent>()?.red ?: 0) shouldBe 0
    }
})
