package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Ghostflame Sliver
 * {B}{R}
 * Creature — Sliver
 * 2/2
 * All Slivers are colorless.
 *
 * "All Slivers" is every Sliver *permanent*, whoever controls it, this one included. Sliver spells
 * and cards off the battlefield keep their colors, so [SetColors] has no `offBattlefield` reach.
 */
val GhostflameSliver = card("Ghostflame Sliver") {
    manaCost = "{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Sliver"
    power = 2
    toughness = 2
    oracleText = "All Slivers are colorless."

    staticAbility {
        ability = SetColors(
            colors = emptySet(),
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.SLIVER))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "239"
        artist = "Luca Zontini"
        flavorText = "\"This breed is on the cusp of evolution. It burns away the markings that connect it to a queen that no longer heeds its call. It seeks a new master. Perhaps I can give it one.\"\n—Freyalise"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64eb10d1-22c6-4848-a7f4-c6ccd2c66dae.jpg?1783943202"
        ruling(
            "2013-07-01",
            "If the creature type of a Sliver changes so it's no longer a Sliver, it will no longer be affected by its own ability. Its ability will continue to affect other Sliver creatures."
        )
    }
}
