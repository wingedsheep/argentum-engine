package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val StarksIngenuity = card("Stark's Ingenuity") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature you control\n" +
        "When this Aura enters, you may pay {X}. If you do, draw X cards.\n" +
        "Whenever you draw a card, put a +1/+1 counter on enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.CreatureYouControl)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.MayPayX(then = Effects.DrawCards(DynamicAmounts.xValue()))
    }

    triggeredAbility {
        trigger = Triggers.you.draws()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.EnchantedPermanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "533"
        artist = "Milivoj Ćeran"
        flavorText = "\"Every detail matters. It's *my* life on the line in this thing.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c090e1b-bfeb-4dd5-9da8-f25b3473d806.jpg?1783903102"
    }
}
