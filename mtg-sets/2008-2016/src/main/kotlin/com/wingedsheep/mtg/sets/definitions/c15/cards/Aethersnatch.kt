package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Aethersnatch = card("Aethersnatch") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Gain control of target spell. You may choose new targets for it. (If that spell becomes a " +
        "permanent, it enters under your control.)"

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.GainControl(t) then Effects.ChangeTriggeringObjectTargets(spell = t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Aaron Miller"
        flavorText = "\"You were saying?\""
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0ce562a9-ca35-4f31-8618-bc26d3d40169.jpg?1783938115"
        ruling("2015-11-04", "If you gain control of a commander spell, the commander’s owner chooses whether to put it in the command zone if it later leaves the battlefield.")
        ruling("2015-11-04", "You may change any or none of the spell’s targets. If you change a target, you must choose a legal target for the spell. If you can’t, you must leave the target unchanged (even if the current target is illegal). Notably, if you were originally chosen as a “target opponent” for a spell you gain control with Aethersnatch, you are now an illegal target as you aren’t your own opponent.")
        ruling("2015-11-04", "Aethersnatch can target any spell, even one without targets.")
        ruling("2015-11-04", "If you gain control of an instant or sorcery spell, it will be put into its owner’s graveyard as it resolves.")
        ruling("2015-11-04", "Combat damage dealt by a commander is tracked without regard to who controlled the commander at the time it dealt damage. For example, say a commander deals 10 combat damage to a player, leaves the battlefield, is recast, and you gain control of it with Aethersnatch. If it deals another 11 combat damage to that same player, they will lose the game.")
    }
}
