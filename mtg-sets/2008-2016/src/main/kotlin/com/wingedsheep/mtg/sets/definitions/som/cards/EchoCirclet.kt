package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup

/**
 * Echo Circlet — Scars of Mirrodin #153
 * {2} · Artifact — Equipment
 *
 * Equipped creature can block an additional creature each combat.
 * Equip {1}
 */
val EchoCirclet = card("Echo Circlet") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature can block an additional creature each combat.\nEquip {1}"

    staticAbility { ability = CanBlockAdditionalForCreatureGroup(count = 1, filter = Filters.EquippedCreature) }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "153"
        artist = "Daarken"
        flavorText = "After the vanishing of the elder generations, the Anvil Tribe developed creative solutions to their personnel shortages."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49e661c6-bc3e-45b4-ae1c-5002e381faf3.jpg?1783941709"
        ruling("2011-01-01", "Destroying or unequipping the Echo Circlet after blockers have been declared will not undo any blocks made by the equipped creature.")
        ruling("2011-01-01", "Echo Circlet's effect is cumulative. If it equips a creature that can already block an additional creature, now it can block three creatures. The same is true if two Echo Circlets equip the same creature, for example.")
    }
}
