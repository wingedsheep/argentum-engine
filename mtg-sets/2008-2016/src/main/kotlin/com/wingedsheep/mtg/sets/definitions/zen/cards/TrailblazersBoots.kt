package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword

/**
 * Trailblazer's Boots
 * {2}
 * Artifact — Equipment
 *
 * Equipped creature has nonbasic landwalk. (It can't be blocked as long as defending player
 * controls a nonbasic land.)
 * Equip {2}
 *
 * Gap 24 (nonbasic landwalk): adds the `Keyword.NONBASIC_LANDWALK` keyword + the evasion check in
 * `BlockEvasionRules.LandwalkRule` (unblockable while the defending player controls any non-basic
 * land). Granted to the equipped creature via the standard `GrantKeyword(..., Filters.EquippedCreature)`
 * static.
 */
val TrailblazersBoots = card("Trailblazer's Boots") {
    manaCost = "{2}"
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature has nonbasic landwalk. (It can't be blocked as long as defending " +
        "player controls a nonbasic land.)\n" +
        "Equip {2}"

    staticAbility {
        ability = GrantKeyword(Keyword.NONBASIC_LANDWALK, Filters.EquippedCreature)
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "208"
        flavorText = "It's much easier to list the places they *haven't* been."
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afeb5a30-016a-465f-bdf0-e2df2d1bef8c.jpg?1783942125"
    }
}
