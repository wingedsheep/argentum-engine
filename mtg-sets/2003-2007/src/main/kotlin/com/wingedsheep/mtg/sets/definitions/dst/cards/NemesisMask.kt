package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.MustBeBlocked

val NemesisMask = card("Nemesis Mask") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "All creatures able to block equipped creature do so.\n" +
        "Equip {3} ({3}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = MustBeBlocked(quota = BlockerQuota.EVERY, filter = Filters.EquippedCreature)
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d6fc3b76-bc51-49ce-8f3f-2314207be4a7.jpg?1783944421"
    }
}
