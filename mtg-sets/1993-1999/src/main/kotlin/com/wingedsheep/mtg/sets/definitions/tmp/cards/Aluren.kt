package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost

val Aluren = card("Aluren") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Any player may cast creature spells with mana value 3 or less without paying their mana costs and " +
        "as though they had flash."

    staticAbility {
        ability = GrantAlternativeCastingCost(
            cost = "{0}",
            spellFilter = GameObjectFilter.Creature.manaValueAtMost(3),
            asThoughFlash = true,
            controllerOnly = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "213"
        artist = "April Lee"
        flavorText = "Squee bounced up and down. \"I sees a horsey, an' a piggy, an' a—\"\n\"If you don't shut up,\" hissed Mirri, \"you'll see a kidney and a spleeny.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/6/268403bc-733d-446e-a7c1-abc957c42bc2.jpg?1783946622"
        ruling("2008-08-01", "If creature with X in its cost is cast this way, X can only be 0.")
        ruling("2004-10-04", "The mana cost of the creatures being cast is still the stated cost on the card, even though you did not pay the cost.")
        ruling("2004-10-04", "Aluren checks the actual printed cost on the creature card, and is not affected by things which allow you to cast the spell for less.")
        ruling("2004-10-04", "You can’t choose to cast a creature as though it had flash via Aluren and still pay the mana cost. You either cast the creature normally, or via Aluren without paying the mana cost.")
        ruling("2004-10-04", "You can’t use Aluren when casting a creature using another alternate means, such as the Morph ability.")
    }
}
