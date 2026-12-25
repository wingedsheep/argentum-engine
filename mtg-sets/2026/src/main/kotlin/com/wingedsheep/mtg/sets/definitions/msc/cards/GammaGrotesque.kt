package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GammaGrotesque = card("Gamma Grotesque") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Gamma Horror Villain"
    power = 3
    toughness = 3
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)\n" +
        "Power-up — {4}{G}{G}: Put three +1/+1 counters on this creature. Then draw a card for each " +
        "creature you control with a counter on it. (Activate each power-up ability only once. Reduce the " +
        "cost by its mana cost if it entered this turn.)"

    keywords(Keyword.VIGILANCE)

    activatedAbility {
        cost = Costs.Mana("{4}{G}{G}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, EffectTarget.Self) then
            Effects.DrawCards(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature.youControl().withAnyCounter()).count())
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "562"
        artist = "Nino Is"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/717c33a4-e9f0-4df9-b484-103f77f557e8.jpg?1783903096"
    }
}
