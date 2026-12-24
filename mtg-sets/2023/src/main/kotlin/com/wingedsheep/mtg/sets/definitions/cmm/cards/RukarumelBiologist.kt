package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantChosenSubtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RukarumelBiologist = card("Rukarumel, Biologist") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "As Rukarumel enters, choose a creature type.\n" +
        "Slivers you control and nontoken creatures you control are the chosen type in addition to their " +
        "other creature types. The same is true for creature spells you control and creature cards you own " +
        "that aren't on the battlefield.\n" +
        "{3}, {T}: Create a 1/1 colorless Sliver creature token."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    staticAbility {
        ability = GrantChosenSubtype(
            filter = GroupFilter(
                GameObjectFilter.Permanent.withSubtype("Sliver").youControl() or
                    GameObjectFilter.Creature.nontoken().youControl()
            ),
            includeControlledSpells = true,
            includeOwnedCardsOutsideBattlefield = true
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Sliver"),
            imageUri = "https://cards.scryfall.io/normal/front/0/0/00f50b09-3253-46a5-8639-5bc90c84b8e1.jpg?1783915237"
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "711"
        artist = "Fariba Khamseh"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b2f7397-9d75-4667-8872-e58a39512583.jpg?1783915489"
        ruling("2023-07-28", "To choose a creature type, you must choose an existing creature type, such as Vampire or Knight. You can't choose multiple creature types, such as \"Vampire Knight.\" Card types such as artifact can't be chosen, nor can subtypes that aren't creature types, such as Jace, Vehicle, or Treasure.")
        ruling("2023-07-28", "Replacement effects that modify creatures of a certain type as they enter will apply after you apply this effect. For example, if Warrior is the chosen creature type and you control Bramblewood Paragon, a Runeclaw Bear would enter the battlefield with an additional +1/+1 counter.")
    }
}
