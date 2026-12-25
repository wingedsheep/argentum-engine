package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JulianBashirFrontierDoctor = card("Julian Bashir, Frontier Doctor") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Doctor"
    power = 1
    toughness = 1
    oracleText = "Seek out — Whenever you draw your second card each turn, put a +1/+1 counter on Julian Bashir.\n" +
        "Whenever Julian Bashir attacks, return target creature card with mana value X or less from your " +
        "graveyard to the battlefield, where X is Julian Bashir's power."

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature.manaValueAtMostDynamic(DynamicAmounts.powerOf(EffectTarget.Self)).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Move(t, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Alexander Mokhov"
        imageUri = "https://cards.scryfall.io/normal/front/0/3/0301c7fe-2acf-4f7b-9941-fd7e44a81e15.jpg?1793111702"
        ruling("2026-10-07", "If the target creature card's mana value is greater than Julian Bashir's power when his last ability resolves (probably because an effect reduced Julian Bashir's power in response), the ability won't resolve and none of its effects will happen. If Julian Bashir is no longer on the battlefield when his last ability resolves, use his power as he last existed on the battlefield to determine whether or not the ability resolves.")
        ruling("2026-10-07", "If a card in a graveyard has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
        ruling("2026-10-07", "A permanent with a seek out ability doesn't need to have been under your control when the first card is drawn for its ability to trigger. As long as you control it when you draw your second card in a turn, that ability will trigger.")
    }
}
