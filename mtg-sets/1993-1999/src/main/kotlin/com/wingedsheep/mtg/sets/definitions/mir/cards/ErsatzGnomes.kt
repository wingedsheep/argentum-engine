package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ErsatzGnomes = card("Ersatz Gnomes") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Gnome"
    power = 1
    toughness = 1
    oracleText = "{T}: Target spell becomes colorless.\n" +
        "{T}: Target permanent becomes colorless until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val spell = target(TargetFilter.SpellOnStack)
        effect = Effects.ChangeColor(spell, emptySet(), Duration.Permanent)
    }

    activatedAbility {
        cost = Costs.Tap
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.ChangeColor(permanent, emptySet(), Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "301"
        artist = "Ron Spencer"
        flavorText = "From jungle to sea, from sea to stone, from stone to field, from field to bone. What am I?\n—Zhalfirin riddle"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a2747ab-00c8-4f59-b9a6-54ff4e99f6c8.jpg?1783947043"
        ruling("2013-04-15", "If Ersatz Gnomes targets a spell that becomes a permanent, the permanent will enter the battlefield colorless and will remain colorless until it leaves the battlefield (or until another effect changes its color).")
    }
}
