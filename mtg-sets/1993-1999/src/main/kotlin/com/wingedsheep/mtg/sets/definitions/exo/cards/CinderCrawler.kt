package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CinderCrawler = card("Cinder Crawler") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Salamander"
    power = 1
    toughness = 2
    oracleText = "{R}: This creature gets +1/+0 until end of turn. Activate only if this creature is blocked."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.SourceMatches(GameObjectFilter.Creature.blocked())))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Jim Nelson"
        flavorText = "The crawler doesn't care what gets in its way. It pushes everything into the boiling muck and waits for the meal to cook."
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a9406050-d76b-4569-a463-e21acaf84166.jpg?1783946513"
    }
}
