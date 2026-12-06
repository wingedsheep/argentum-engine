package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

/**
 * Lodestone Golem
 * {4}
 * Artifact Creature — Golem
 * 5/3
 * Nonartifact spells cost {1} more to cast.
 *
 * Symmetric tax: every player's nonartifact spells, the controller's own included — the same
 * SpellCostTarget.AnyCaster shape as Thalia, Guardian of Thraben.
 */
val LodestoneGolem = card("Lodestone Golem") {
    manaCost = "{4}"
    typeLine = "Artifact Creature — Golem"
    power = 5
    toughness = 3
    oracleText = "Nonartifact spells cost {1} more to cast."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.AnyCaster(GameObjectFilter.Nonartifact),
            modification = CostModification.IncreaseGeneric(1),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "127"
        artist = "Chris Rahn"
        flavorText = "\"Somehow it warps the Æther. It brings a strange weight, a blockade in the flow of spellcraft.\"\n—Noyan Dar, Tazeem lullmage"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bb0ee6a-852a-4f1e-8f03-40b6d505bc82.jpg?1783942039"
        ruling("2010-03-01", "The ability affects each spell that's not an artifact spell, including your own.")
        ruling("2010-03-01", "The ability affects the total cost of each nonartifact spell, but it doesn't change that spell's mana cost or mana value. The extra mana also doesn't change how many times you kicked the spell or what the value of X is (if applicable).")
    }
}
