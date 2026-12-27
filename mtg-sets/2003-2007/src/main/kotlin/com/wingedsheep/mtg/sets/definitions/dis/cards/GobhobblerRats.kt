package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GobhobblerRats = card("Gobhobbler Rats") {
    manaCost = "{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Rat"
    power = 2
    toughness = 2
    oracleText = "Hellbent — As long as you have no cards in hand, this creature gets +1/+0 and has " +
        "\"{B}: Regenerate this creature.\" (The next time it would be destroyed this turn, instead tap it, " +
        "remove it from combat, and heal all damage on it.)"

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 1, toughnessBonus = 0, filter = GroupFilter.source()),
            condition = Conditions.EmptyHand
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantActivatedAbility(
                ability = grantedActivatedAbility {
                    cost = Costs.Mana("{B}")
                    effect = Effects.Regenerate(EffectTarget.Self)
                    description = "{B}: Regenerate this creature."
                },
                filter = GroupFilter.source()
            ),
            condition = Conditions.EmptyHand
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Michael Sutfin"
        flavorText = "Lyzolda's pet rats eat better than the average citizen. In fact, they can usually be found " +
            "eating the average citizen."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae123ca6-2b96-4bbe-82b2-0be294edff80.jpg?1783943401"
    }
}
