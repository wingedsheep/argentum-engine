package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter

val GoblinCohort = card("Goblin Cohort") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 2
    toughness = 2
    oracleText = "This creature can't attack unless you've cast a creature spell this turn."

    staticAbility {
        ability = CantAttackUnless(Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Darrell Riche"
        flavorText = "Akki shells provided good protection when downhill charging became headlong tumbling."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/8964afec-50a9-45c4-bd2b-d06f8e75f4ae.jpg?1783944189"
    }
}
