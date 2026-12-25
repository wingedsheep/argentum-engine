package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Seton's Scout — Torment #138
 * {1}{G} · Creature — Centaur Druid Scout Archer · 2/1
 *
 * Reach (This creature can block creatures with flying.)
 * Threshold — This creature gets +2/+2 as long as there are seven or more cards in your graveyard.
 *
 * "Threshold" is an ability word (CR 207.2c); the ability it labels is a plain conditional
 * static ability.
 */
val SetonsScout = card("Seton's Scout") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Centaur Druid Scout Archer"
    power = 2
    toughness = 1
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Threshold — This creature gets +2/+2 as long as there are seven or more cards in your graveyard."

    keywords(Keyword.REACH)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 2, toughnessBonus = 2, filter = GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Mark Romanoski"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/732bf7bb-5326-4742-8311-96ddbfe14b38.jpg?1783945140"
    }
}
