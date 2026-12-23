package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CloakOfInvisibility = card("Cloak of Invisibility") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has phasing and can't be blocked except by Walls. (It phases in or out before " +
        "its controller untaps during each of their untap steps. While it's phased out, it's treated as " +
        "though it doesn't exist.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility { ability = GrantKeyword(Keyword.PHASING) }
    staticAbility {
        ability = CantBeBlockedExceptBy(
            blockerFilter = GameObjectFilter.Permanent.withSubtype(Subtype.WALL),
            filter = GroupFilter.attachedCreature()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "John Coulthart"
        flavorText = "\"Useful . . . if you can find it.\"\n—Pashad ibn Asim, Suq'Ata trader"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f6e21e6-fb3e-49c1-b5a0-499faf66d279.jpg?1783947112"
    }
}
