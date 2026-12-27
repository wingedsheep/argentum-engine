package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HereComesANewHero = card("Here Comes a New Hero!") {
    manaCost = "{X}{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player draws X cards. Create a token that's a copy of up to one target creature with mana value X or less."

    spell {
        val player = target(Targets.Player)
        val creature = target(TargetFilter(GameObjectFilter.Creature.manaValueAtMostX()), optional = true)
        effect = Effects.DrawCards(DynamicAmounts.xValue(), player) then Effects.CreateTokenCopyOfTarget(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Leonardo Santanna"
        flavorText = "\"Give me a recap. Are we winning or losing?\""
        imageUri = "https://cards.scryfall.io/normal/front/0/9/096a07e2-c213-4f8a-852f-813435bf1655.jpg?1783904174"
        ruling("2026-01-27", "If the creature copied by the token had any \"when [this creature] enters\" abilities, the token also has those abilities, and they'll trigger when it's created. Similarly, any \"as [this creature] enters\" or \"[this creature] enters with\" abilities that the token has copied will also work.")
        ruling("2026-01-27", "The token copies exactly what was printed on the original creature (unless that creature is copying something else or is a token; see below). It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or any Auras or Equipment attached to it, or any non-copy effects that have changed its types, color, power and toughness, and so on.")
        ruling("2026-01-27", "If the copied creature is a token, the new token that's created copies the original characteristics of that token as stated by the effect that created the token.")
        ruling("2026-01-27", "If the copied creature is copying something else, then the token enters as whatever that creature copied.")
        ruling("2026-01-27", "If the copied creature has {X} in its mana cost, X is 0. This is also true when calculating the mana value of a creature on the battlefield in order to determine whether or not the creature is a legal target for this spell.")
    }
}
