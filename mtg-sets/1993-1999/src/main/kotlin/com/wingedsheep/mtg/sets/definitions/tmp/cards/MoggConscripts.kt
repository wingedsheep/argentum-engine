package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MoggConscripts = card("Mogg Conscripts") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 2
    toughness = 2
    oracleText = "This creature can't attack unless you've cast a creature spell this turn."

    staticAbility {
        ability = CantAttackUnless(Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "189"
        artist = "Pete Venters"
        flavorText = "\"Torahn's horns! They've seen us. Now, statue, you must fight to save yourself!\"\n—Tahngarth, aboard the *Predator*"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73719325-b091-4464-b0b0-77dfbb19562a.jpg?1783946627"
        ruling("2008-04-01", "A “creature spell” is any spell with the type Creature, even if it has other types such as Artifact or Enchantment. Older cards of type Summon are also Creature spells.")
    }
}
