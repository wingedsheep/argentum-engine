package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MalignantGrowth = card("Malignant Growth") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of your upkeep, put a growth counter on this enchantment.\n" +
        "At the beginning of each opponent's draw step, that player draws an additional card for each " +
        "growth counter on this enchantment, then this enchantment deals damage to the player equal to the " +
        "number of cards they drew this way."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.GROWTH, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.beginningOf(Step.DRAW)
        val player = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        effect = Effects.Pipeline {
            val drawn = DynamicAmounts.cardsDrawnThisTurn(Player.TriggeringPlayer)
            val before = storeNumber(drawn)
            run(Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.GROWTH), player))
            run(Effects.DealDamage(drawn - before.amount, player))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "272"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/7/6/760b6703-ac92-45f6-8c32-60f760eba866.jpg?1783947051"
        ruling("2013-04-15", "The triggered ability is put onto the stack after you have already drawn your card for the turn.")
        ruling("2004-10-04", "In multiplayer games it affects all opponents.")
    }
}
