package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Prismatic Omen — Shadowmoor #126 (canonical printing)
 * {1}{G} · Enchantment · Rare
 *
 * Lands you control are every basic land type in addition to their other types.
 *
 * A layer-4 type-adding static over the lands you control — Urborg, Tomb of Yawgmoth's shape with
 * all five basic land types and a "you control" filter. The mana abilities those lands gain are not
 * scripted: each basic land type's intrinsic "{T}: Add [mana]" is derived from the projected
 * subtypes by the engine (CR 305.6). Existing subtypes and abilities are kept.
 */
val PrismaticOmen = card("Prismatic Omen") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Lands you control are every basic land type in addition to their other types."

    staticAbility {
        ability = GrantAdditionalTypesToGroup(
            filter = GroupFilter(GameObjectFilter.Land.youControl()),
            addSubtypes = Subtype.ALL_BASIC_LAND_TYPES.toList()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "John Avon"
        flavorText = "In times of portent, the land sculpts itself in accordance with the sigils burned on the sky."
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e75594cc-de47-49f2-9a8b-ba76c576368e.jpg?1783942741"
        ruling("2008-05-01", "Each land you control will have the land types Plains, Island, Swamp, Mountain, and Forest. They'll also have the mana ability of each basic land type (for example, Forests can tap to produce {G}). They'll still have their other subtypes and abilities.")
        ruling("2008-05-01", "Giving a land extra basic land types doesn't change its name or whether it's legendary or basic.")
    }
}
