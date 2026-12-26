package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Nantuko Blightcutter — Torment #131
 * {2}{G} · Creature — Insect Druid · 2/2
 *
 * Protection from black
 * Threshold — This creature gets +1/+1 for each black permanent your opponents control as long as there
 * are seven or more cards in your graveyard.
 */
val NantukoBlightcutter = card("Nantuko Blightcutter") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect Druid"
    power = 2
    toughness = 2
    oracleText = "Protection from black\n" +
        "Threshold — This creature gets +1/+1 for each black permanent your opponents control as long as " +
        "there are seven or more cards in your graveyard."

    keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))

    val blackPermanents = DynamicAmounts.battlefield(
        Player.EachOpponent,
        GameObjectFilter.Permanent.withColor(Color.BLACK),
    ).count()

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantDynamicStats(
                filter = GroupFilter.source(),
                powerBonus = blackPermanents,
                toughnessBonus = blackPermanents,
            ),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42a6f1b6-e1ed-497a-b50e-1bfa257c18c0.jpg?1783945141"
    }
}
