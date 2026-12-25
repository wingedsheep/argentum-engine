package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.withoutSubtypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RaiseThePalisade = card("Raise the Palisade") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Choose a creature type. Return all creatures that aren't of the chosen type to their owners' hands."

    spell {
        effect = Effects.Pipeline {
            val chosen = chooseOption(OptionType.CREATURE_TYPE)
            val creatures = gather(GameObjectFilter.Creature.withoutSubtypeFromVariable(chosen))
            run(Effects.ForEachInCollection(creatures, Effects.ReturnToHand(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Jason Kang"
        flavorText = "She seemed tall beyond measurement, and beautiful beyond enduring, terrible and worshipful."
        imageUri = "https://cards.scryfall.io/normal/front/7/9/7966eb7a-0ef7-470f-9769-0d5f45f0395b.jpg?1783916033"
        ruling("2023-06-16", "To choose a creature type, you must choose an existing creature type, such as Halfling or Scout. You can't choose multiple creature types, such as \"Halfling Scout.\" Card types such as artifacts can't be chosen, nor can subtypes that aren't creature types, such as Forest, Equipment, or Food.")
    }
}
