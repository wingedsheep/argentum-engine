package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GhostLitDrifter = card("Ghost-Lit Drifter") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{2}{U}: Another target creature gains flying until end of turn.\n" +
        "Channel — {X}{U}, Discard this card: X target creatures gain flying until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{2}{U}")
        val x = target(TargetFilter.Creature.other())
        effect = Effects.GrantKeyword(Keyword.FLYING, x)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{U}"), Costs.DiscardSelf)
        activateFromZone = Zone.HAND
        targets(TargetFilter.Creature, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.GrantKeyword(Keyword.FLYING, EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45"
        artist = "Mila Pesic"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a8cd89e-d849-4107-a629-98eae4c91489.jpg?1783926878"
    }
}
