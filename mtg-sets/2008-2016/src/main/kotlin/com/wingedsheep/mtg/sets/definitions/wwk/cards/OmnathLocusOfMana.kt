package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.RetainUnspentColoredMana
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Omnath, Locus of Mana
 * {2}{G}
 * Legendary Creature — Elemental
 * 1/1
 * You don't lose unspent green mana as steps and phases end.
 * Omnath gets +1/+1 for each unspent green mana you have.
 *
 * The retention clause is `RetainUnspentColoredMana(GREEN)`; the self-buff is a layer-7c
 * `GrantDynamicStats` on the source reading `UnspentMana(You, GREEN)`, so it follows the pool live.
 */
val OmnathLocusOfMana = card("Omnath, Locus of Mana") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Elemental"
    power = 1
    toughness = 1
    oracleText = "You don't lose unspent green mana as steps and phases end.\n" +
        "Omnath gets +1/+1 for each unspent green mana you have."

    staticAbility {
        ability = RetainUnspentColoredMana(Color.GREEN)
    }

    staticAbility {
        val greenMana = DynamicAmounts.unspentMana(Player.You, Color.GREEN)
        ability = GrantDynamicStats(
            filter = GroupFilter.source(),
            powerBonus = greenMana,
            toughnessBonus = greenMana,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "109"
        artist = "Mike Bierek"
        flavorText = "It gathers against the coming storm."
        imageUri = "https://cards.scryfall.io/normal/front/6/9/694579c6-f739-45df-8adf-b0c540a904a1.jpg?1783942043"
    }
}
