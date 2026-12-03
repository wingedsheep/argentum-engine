package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.SynergyAxes
import com.wingedsheep.ai.engine.knowledge.SynergyAxis
import com.wingedsheep.mtg.sets.definitions.lgn.cards.CallerOfTheClaw
import com.wingedsheep.mtg.sets.definitions.nph.cards.FreshMeat
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain

/**
 * An amount read off the turn's death history — "for each creature put into your graveyard from the
 * battlefield this turn" (Fresh Meat, Caller of the Claw), "for each creature that died under your
 * control this turn" — grows with the deaths the death axis feeds, so the card pays that axis off and
 * the deckbuilder sees it beside sac outlets and token makers. Counting only opponents' deaths pays
 * off removal instead.
 */
class DeathHistoryCountSynergyAxesTest : FunSpec({

    test("an owner-filtered death count rewards the death axis") {
        SynergyAxes.of(FreshMeat).rewards shouldContain SynergyAxis.DEATH
        SynergyAxes.of(CallerOfTheClaw).rewards shouldContain SynergyAxis.DEATH
    }

    test("a died-under-your-control tracker rewards the death axis") {
        val card = card("Test Mourning") {
            manaCost = "{1}{B}"
            typeLine = "Sorcery"
            spell { effect = Effects.DrawCards(DynamicAmounts.creaturesDiedThisTurn(Player.You)) }
        }
        SynergyAxes.of(card).rewards shouldContain SynergyAxis.DEATH
    }

    test("counting only opponents' deaths does not") {
        val tracked = card("Test Gloating") {
            manaCost = "{1}{B}"
            typeLine = "Sorcery"
            spell { effect = Effects.DrawCards(DynamicAmounts.creaturesDiedThisTurn(Player.EachOpponent)) }
        }
        val owned = card("Test Trophy") {
            manaCost = "{1}{B}"
            typeLine = "Sorcery"
            spell {
                effect = Effects.DrawCards(
                    DynamicAmounts.creaturesDiedThisTurnMatching(GameObjectFilter.Creature.ownedByOpponent())
                )
            }
        }
        SynergyAxes.of(tracked).rewards shouldNotContain SynergyAxis.DEATH
        SynergyAxes.of(owned).rewards shouldNotContain SynergyAxis.DEATH
    }
})
