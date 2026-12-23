package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SeaTroll = card("Sea Troll") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Troll"
    power = 2
    toughness = 1
    oracleText = "{U}: Regenerate this creature. Activate only if this creature blocked or was blocked by a blue " +
        "creature this turn."

    activatedAbility {
        cost = Costs.Mana("{U}")
        effect = Effects.Regenerate(EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(
            Conditions.SourceMatches(
                GameObjectFilter.Any.blockedOrWasBlockedByThisTurn(GameObjectFilter.Creature.withColor(Color.BLUE))
            )
        ))
        description = "{U}: Regenerate this creature. Activate only if this creature blocked or was blocked " +
            "by a blue creature this turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Daniel Gelon"
        flavorText = "\"I've seen those Trolls devour a drowning sailor faster than his lungs could fill with water.\"\n—Zeki, Reef Pirate"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7da23d4-f9fb-40a5-8395-51b47a064600.jpg?1783947293"
    }
}
