package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Nantuko Calmer — Torment #132
 * {2}{G}{G} · Creature — Insect Druid · 2/3
 *
 * {G}, {T}, Sacrifice this creature: Destroy target enchantment.
 * Threshold — This creature gets +1/+1 as long as there are seven or more cards in your graveyard.
 *
 * "Threshold" is an ability word (CR 207.2c); the ability it labels is a plain conditional
 * static ability.
 */
val NantukoCalmer = card("Nantuko Calmer") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect Druid"
    power = 2
    toughness = 3
    oracleText = "{G}, {T}, Sacrifice this creature: Destroy target enchantment.\n" +
        "Threshold — This creature gets +1/+1 as long as there are seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Tap, Costs.SacrificeSelf)
        val enchantment = target(TargetFilter.Enchantment)
        effect = Effects.Destroy(enchantment)
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 1, toughnessBonus = 1, filter = GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "132"
        artist = "Mark Romanoski"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c76b1198-feff-437c-9d4c-94785144c98f.jpg?1783945141"
    }
}
