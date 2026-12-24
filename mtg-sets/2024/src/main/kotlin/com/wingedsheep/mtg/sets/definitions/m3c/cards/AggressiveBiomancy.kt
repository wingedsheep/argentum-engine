package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AggressiveBiomancy = card("Aggressive Biomancy") {
    manaCost = "{X}{X}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Sorcery"
    oracleText = "Create X tokens that are copies of target creature you control, except they have \"When this token " +
        "enters, it fights up to one target creature you don't control.\""

    spell {
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.CreateTokenCopyOfTarget(
            target = t,
            count = DynamicAmounts.xValue(),
            triggeredAbilities = listOf(grantedTriggeredAbility {
                trigger = Triggers.self.enters()
                val foe = target(TargetFilter(GameObjectFilter.Creature.youDontControl()), optional = true)
                effect = Effects.Fight(EffectTarget.Self, foe)
            }),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Dominik Mayer"
        flavorText = "\"I am an esteemed scientist. Base violence is beneath me. Luckily, it's not beneath my subjects.\"\n—Gulistan, Simic biomancer"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24cf121b-c6ad-4425-a2fc-7ce185cd30ef.jpg?1783911417"
        ruling("2024-06-07", "If the copied creature is copying something else, then the tokens enter the battlefield as whatever that creature copied, with the listed exception.")
        ruling("2024-06-07", "If the copied creature has {X} in its mana cost, X is 0.")
        ruling("2024-06-07", "Any enters-the-battlefield abilities of the copied creature will trigger when the tokens enter the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the creature will also work.")
        ruling("2024-06-07", "If the copied creature is itself a token, the tokens created by Aggressive Biomancy copy the original characteristics of that token as stated by the effect that created it, with the listed exception.")
        ruling("2024-06-07", "The tokens copy exactly what was printed on the original creature and nothing else, with the listed exception (unless that creature is itself copying something else; see below). They don't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
    }
}
