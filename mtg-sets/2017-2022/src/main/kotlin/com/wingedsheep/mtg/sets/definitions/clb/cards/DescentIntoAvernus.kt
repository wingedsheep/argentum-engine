package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DescentIntoAvernus = card("Descent into Avernus") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, put two descent counters on this enchantment. Then each player " +
        "creates X Treasure tokens and this enchantment deals X damage to each player, where X is the " +
        "number of descent counters on this enchantment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.DESCENT, 2, EffectTarget.Self) then Effects.ForEachPlayer(Player.Each, CreatePredefinedTokenEffect("Treasure", dynamicCount = DynamicAmounts.countersOnSelf(CounterType.DESCENT), controller = EffectTarget.IterationEntity)) then Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.DESCENT), EffectTarget.PlayerRef(Player.Each))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "169"
        artist = "Bruce Brenneise"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/faadf72f-b2d5-4271-8d5c-a586acf63453.jpg?1783922742"
    }
}
