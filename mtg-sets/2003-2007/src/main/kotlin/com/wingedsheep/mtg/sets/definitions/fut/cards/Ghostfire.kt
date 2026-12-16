package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Ghostfire
 * {2}{R}
 * Instant
 *
 * Ghostfire is colorless.
 * Ghostfire deals 3 damage to any target.
 *
 * "Ghostfire is colorless" is a characteristic-defining self-[SetColors] with no colors: the SDK
 * folds it into the card's own colors (`CardDefinition.selfDefinedColors`), so Ghostfire is
 * colorless in every zone and its damage comes from a colorless source. Its color identity stays
 * red (CR 903.4 reads the {R} in its mana cost).
 */
val Ghostfire = card("Ghostfire") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Ghostfire is colorless.\n" +
        "Ghostfire deals 3 damage to any target."

    staticAbility {
        ability = SetColors(colors = emptySet(), filter = GroupFilter.source())
    }

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "115"
        artist = "Cyril Van Der Haegen"
        flavorText = "Only those gifted with the eye of Ugin, the spirit dragon, can see his fiery breath."
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a60475e5-0d37-4af0-b717-da4c8dea45ac.jpg?1783943102"
        ruling("2007-05-01", "Ghostfire is colorless in all zones. Its damage comes from a colorless source.")
    }
}
