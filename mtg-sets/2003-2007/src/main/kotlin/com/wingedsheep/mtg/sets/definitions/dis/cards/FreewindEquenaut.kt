package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FreewindEquenaut = card("Freewind Equenaut") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Archer"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "As long as this creature is enchanted, it has \"{T}: This creature deals 2 damage to target attacking or " +
        "blocking creature.\""

    keywords(Keyword.FLYING)

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val creature = target(TargetFilter.AttackingOrBlockingCreature)
                effect = Effects.DealDamage(2, creature)
            },
            filter = GroupFilter.source()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Rebecca Guay"
        flavorText = "Confront her, and feel the hooves of her steed. Ignore her, and feel the sting of her arrow."
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b82b76d-697b-4312-aab5-bf741c207438.jpg?1783943446"
    }
}
