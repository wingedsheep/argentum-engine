package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.CollectionSlot
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.withChosenSubtype
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KindredCharge = card("Kindred Charge") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose a creature type. For each creature you control of the chosen type, create a token that's a " +
        "copy of that creature. Those tokens gain haste. Exile them at the beginning of the next end step."

    spell {
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.CREATURE_TYPE)
            run(Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.youControl()).withChosenSubtype(type),
                Effects.CreateTokenCopyOfTarget(EffectTarget.IterationEntity, exileAtStep = Step.END) then
                    Effects.ForEachInCollection(
                        CollectionSlot.CreatedTokens,
                        Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity, Duration.Permanent),
                    ),
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Dan Murayama Scott"
        flavorText = "For goblins, quantity is quality."
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e7dc7f0-ba05-4a13-b8e0-7f536fbf0f34.jpg?1783935941"
        ruling("2017-08-25", "You can't choose multiple creature types, such as \"Cat Warrior.\" A Cat Warrior is both a Cat and a Warrior. It's affected by anything that affects either type and unaffected by things that affect non-Cat or non-Warrior creatures.")
        ruling("2017-08-25", "You must choose an existing creature type, such as Vampire or Cat. Card types such as \"artifact\" can't be chosen.")
        ruling("2024-07-26", "Each token copies exactly what was printed on the original creature and nothing else (unless that creature is copying something else; see below). It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its types, color, or so on.")
        ruling("2024-07-26", "You must choose an existing creature type, such as Bird or Wizard. Card types such as artifact can’t be chosen.")
        ruling("2024-07-26", "Any “enters” abilities of the copied creature will trigger when the token enters. Any “as [this creature] enters” or “[this creature] enters with” abilities of the copied creature will also work.")
        ruling("2024-07-26", "If the original creature is copying something else, the token enters as whatever that creature copied.")
    }
}
