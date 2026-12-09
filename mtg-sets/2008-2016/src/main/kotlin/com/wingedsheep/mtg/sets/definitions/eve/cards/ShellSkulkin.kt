package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Shell Skulkin
 * {4}
 * Artifact Creature — Scarecrow
 * 3/2
 * {3}: Target blue creature gains shroud until end of turn.
 */
val ShellSkulkin = card("Shell Skulkin") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Scarecrow"
    power = 3
    toughness = 2
    oracleText = "{3}: Target blue creature gains shroud until end of turn. " +
        "(It can't be the target of spells or abilities.)"

    activatedAbility {
        cost = Costs.Mana("{3}")
        val creature = target(TargetFilter.Creature.withColor(Color.BLUE))
        effect = Effects.GrantKeyword(Keyword.SHROUD, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "173"
        artist = "Cole Eastburn"
        flavorText = "Skulkins confer strange benefits on unsuspecting patrons."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0953373-66e1-4af1-a4ec-cc990e20a1de.jpg"
    }
}
