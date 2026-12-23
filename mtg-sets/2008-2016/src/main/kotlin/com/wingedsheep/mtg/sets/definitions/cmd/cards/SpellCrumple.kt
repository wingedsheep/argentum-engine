package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpellCrumple = card("Spell Crumple") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. If that spell is countered this way, put it on the bottom of its owner's " +
        "library instead of into that player's graveyard. Put Spell Crumple on the bottom of its owner's " +
        "library."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterSpellToLibrary(LibraryChoicePosition.Bottom)
        selfPutOnBottomOfLibrary()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/2247df4a-c5d8-4b34-b3a6-3c958eb65f94.jpg?1783941233"
        ruling("2011-09-22", "If the spell is an illegal target when Spell Crumple tries to resolve, it won’t resolve and none of its effects will happen. Spell Crumple will be put into its owner’s graveyard.")
        ruling("2011-09-22", "If the targeted spell can’t be countered, it won’t be put onto the bottom of its owner’s library. Spell Crumple will still be put on the bottom of its owner’s library.")
    }
}
