package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GreaterStoneSpirit = card("Greater Stone Spirit") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Spirit"
    power = 4
    toughness = 4
    oracleText = "This creature can't be blocked by creatures with flying.\n" +
        "{2}{R}: Until end of turn, target creature gets +0/+2 and gains \"{R}: This creature gets +1/+0 until end of turn.\""

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.withKeyword(Keyword.FLYING))
    }

    activatedAbility {
        cost = Costs.Mana("{2}{R}")
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(0, 2, creature) then
            Effects.GrantActivatedAbility(
                ability = grantedActivatedAbility {
                    cost = Costs.Mana("{R}")
                    effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
                },
                target = creature
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "84"
        artist = "Yokota Katsumi"
        flavorText = "Having charted their way up the difficult face, the two mountaineers had to contend with the mountain's decision to stand up."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77697b16-7faa-400d-a865-732c8b0d3d41.jpg?1783943339"
        ruling("2006-07-15", "After Greater Stone Spirit’s activated ability is activated, the affected creature gains an activated ability that only that creature’s controller can activate.")
    }
}
