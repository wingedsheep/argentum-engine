package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.dom.cards.ShortSword
import com.wingedsheep.mtg.sets.definitions.lea.cards.HolyStrength
import com.wingedsheep.mtg.sets.definitions.nec.cards.KoseiPenitentWarlord
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class KoseiPenitentWarlordScenarioTest : FunSpec({
    test("Kosei draws for combat damage and deals that much only to the other opponent") {
        val game = GameTestDriver()
        game.registerCards(TestCards.all + listOf(KoseiPenitentWarlord, HolyStrength, ShortSword))
        val (attacker, defender, other) = game.initMultiplayer(List(3) { Deck.of("Mountain" to 40) })
        game.passPriorityUntil(Step.PRECOMBAT_MAIN)
        val kosei = game.putCreatureOnBattlefield(attacker, "Kosei, Penitent Warlord")
        game.removeSummoningSickness(kosei)
        val aura = game.putPermanentOnBattlefield(attacker, "Holy Strength")
        val sword = game.putPermanentOnBattlefield(attacker, "Short Sword")
        game.replaceState(
            game.state.updateEntity(kosei) {
                it.with(AttachmentsComponent(listOf(aura, sword)))
                    .with(CountersComponent().withAdded(CounterType.PLUS_ONE_PLUS_ONE, 1))
            }.updateEntity(aura) { it.with(AttachedToComponent(kosei)) }
                .updateEntity(sword) { it.with(AttachedToComponent(kosei)) }
        )

        game.passPriorityUntil(Step.DECLARE_ATTACKERS)
        val before = game.getHandSize(attacker)
        game.state.projectedState.getPower(kosei) shouldBe 3
        game.declareAttackers(attacker, listOf(kosei), defender).error shouldBe null
        game.passPriorityUntil(Step.POSTCOMBAT_MAIN)

        game.getHandSize(attacker) shouldBe before + 3
        game.getLifeTotal(defender) shouldBe 17
        game.getLifeTotal(other) shouldBe 17
    }
})
