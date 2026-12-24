package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantChosenSubtype
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TitanOfLittjara = card("Titan of Littjara") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 6
    toughness = 6
    oracleText = "As this creature enters, choose a creature type.\n" +
        "This creature is the chosen type in addition to its other types.\n" +
        "Whenever this creature enters or attacks, you may draw a card for each other creature you control " +
        "that shares a creature type with it. If you do, discard a card."

    replacementEffect(EntersWithChoice(ChoiceType.CREATURE_TYPE))

    staticAbility {
        ability = GrantChosenSubtype()
    }

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        optional = true
        effect = Effects.DrawCards(
            DynamicAmounts.battlefield(
                Player.You, GameObjectFilter.Creature.sharingCreatureTypeWith(EffectTarget.Self), excludeSelf = true
            ).count()
        ) then Effects.Discard(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "728"
        artist = "Aldo Domínguez"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62807f83-b219-4769-afdd-2870deeb93c0.jpg?1783915483"
        ruling("2023-07-28", "To choose a creature type, you must choose an existing creature type, such as Vampire or Knight. You can't choose multiple creature types, such as \"Vampire Knight.\" Card types such as artifact can't be chosen, nor can subtypes that aren't creature types, such as Jace, Vehicle, or Treasure.")
        ruling("2023-07-28", "The choice of creature type is made as Titan of Littjara enters the battlefield. Players can't respond to this choice. Titan of Littjara's second ability starts applying immediately.")
    }
}
