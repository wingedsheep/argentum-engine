package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SpeciesSpecialist = card("Species Specialist") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warrior"
    power = 2
    toughness = 3
    oracleText = "As this creature enters, choose a creature type.\n" +
        "Whenever a creature of the chosen type dies, you may draw a card."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.withChosenSubtype()).dies()
        optional = true
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Paul Scott Canavan"
        flavorText = "\"I don't have anything against Snapdax. I'm just more of a dog person.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb2cbf12-7f35-4162-b1a0-89a1632728c7.jpg?1783931217"
        ruling("2020-04-17", "If Species Specialist happens to have the chosen creature type, its ability triggers when it dies.")
        ruling("2020-04-17", "If a creature of the chosen type dies at the same time as Species Specialist, its ability triggers for that creature.")
        ruling("2020-04-17", "You must choose an existing creature type, such as Human or Warrior. Card types such as artifact and supertypes such as legendary can’t be chosen.")
    }
}
