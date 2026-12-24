package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TChallaTheBlackPanther = card("T'Challa, the Black Panther") {
    manaCost = "{1}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Human Noble Hero"
    power = 2
    toughness = 2
    oracleText = "Whenever T'Challa enters or attacks, create a tapped Vibranium token. (It's an artifact with " +
        "indestructible and \"{T}: Add {C}. This mana can't be spent to cast a nonartifact spell.\")\n" +
        "Whenever you cast an artifact spell with mana value 4 or greater, put two +1/+1 counters on " +
        "T'Challa."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.CreatePredefinedToken("Vibranium", tapped = true)
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Artifact.manaValueAtLeast(4))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Eli Minaya"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c1c8ad61-b7e1-446c-8b74-6e29371ea1d5.jpg?1783903301"
    }
}
