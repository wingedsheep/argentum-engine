package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ColorlessDamageSources

val GhostlyFlame = card("Ghostly Flame") {
    manaCost = "{B}{R}"
    colorIdentity = "BR"
    typeLine = "Enchantment"
    oracleText = "Black and/or red permanents and spells are colorless sources of damage."

    staticAbility {
        ability = ColorlessDamageSources(setOf(Color.BLACK, Color.RED))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "292"
        artist = "Randy Gallegos"
        flavorText = "\"Walk slowly when in the nether world, and seek that which calls.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/6314344b-6493-4142-9c76-da9b90b8d3e1.jpg?1783947466"
        ruling("2004-10-04", "It does not change the color of the source, so that things that trigger on a red spell doing damage will still trigger. The damage itself thinks it came from a colorless source, however.")
        ruling("2004-10-04", "Does not make red and black spells and permanents colorless. They still have color. A red spell can’t target a creature with Protection from Red due to this. The spells just act like colorless sources when dealing damage.")
        ruling("2004-10-04", "If the source has more than one color but at least one is red or black, then the damage is colorless and all the other colors are forgotten.")
        ruling("2004-10-04", "The effect is continuous and applies whenever something looks at the damage. If this card leaves the battlefield, damage from red and black spells will appear as its normal color. In other words, the color was not removed from the damage, the color just could not be determined while this card is in effect.")
    }
}
