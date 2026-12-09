package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Deepchannel Mentor
 * {5}{U}
 * Creature — Merfolk Rogue
 * 2 / 2
 *
 * Blue creatures you control can't be blocked.
 *
 * - The filter is read against projected colours, so a creature turned blue by an effect also
 *   becomes unblockable, and the Mentor itself (blue) is covered.
 */
val DeepchannelMentor = card("Deepchannel Mentor") {
    manaCost = "{5}{U}"
    typeLine = "Creature — Merfolk Rogue"
    power = 2
    toughness = 2
    oracleText = "Blue creatures you control can't be blocked."

    staticAbility {
        ability = CantBeBlocked(GroupFilter(GameObjectFilter.Creature.withColor(Color.BLUE).youControl()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Jesper Ejsing"
        flavorText = "The rivers can no longer provide safe passage for travelers and commerce. They serve only as highways for raiders and channels for blood and woe."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8ae429d-c09d-4818-8eb8-7e1c97e4b0c9.jpg"
    }
}
