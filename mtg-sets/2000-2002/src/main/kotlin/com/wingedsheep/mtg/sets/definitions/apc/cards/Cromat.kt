package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Cromat = card("Cromat") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Illusion"
    power = 5
    toughness = 5
    oracleText = "{W}{B}: Destroy target creature blocking or blocked by Cromat.\n" +
        "{U}{R}: Cromat gains flying until end of turn.\n" +
        "{B}{G}: Regenerate Cromat.\n" +
        "{R}{W}: Cromat gets +1/+1 until end of turn.\n" +
        "{G}{U}: Put Cromat on top of its owner's library."

    activatedAbility {
        cost = Costs.Mana("{W}{B}")
        val t = target(TargetFilter(GameObjectFilter.Creature.blockingOrBlockedBySource()))
        effect = Effects.Destroy(t)
    }

    activatedAbility {
        cost = Costs.Mana("{U}{R}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{B}{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{R}{W}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{G}{U}")
        effect = Effects.PutOnTopOfLibrary(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "94"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d9e0a23-d2a8-40a6-9076-ed6fb539141b.jpg?1783945336"
    }
}
