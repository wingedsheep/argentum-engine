package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Magus of the Disk — Time Spiral #27
 * {2}{W}{W} · Creature — Human Wizard · 2/4 · Rare
 *
 * This creature enters tapped.
 * {1}, {T}: Destroy all artifacts, creatures, and enchantments.
 *
 * The creature version of Nevinyrral's Disk. The wipe is one simultaneous destruction that includes
 * the Magus itself, and it allows regeneration. `Costs.Tap` on a creature is subject to summoning
 * sickness.
 */
val MagusOfTheDisk = card("Magus of the Disk") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 4
    oracleText = "This creature enters tapped.\n{1}, {T}: Destroy all artifacts, creatures, and enchantments."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.DestroyAll(GameObjectFilter.ArtifactCreatureOrEnchantment)
        description = "{1}, {T}: Destroy all artifacts, creatures, and enchantments."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Jeremy Jarvis"
        flavorText = "Studying the journals of the necromage Nevinyrral leaves disciples gripped with the urge to exercise his draconian judgment."
        imageUri = "https://cards.scryfall.io/normal/front/f/e/febbea40-74c7-431f-a88f-c15d4fdda89d.jpg?1783943253"
        ruling("2013-07-01", "If an effect gives Magus of the Disk indestructible or regenerates it, it won’t be destroyed by its ability.")
    }
}
