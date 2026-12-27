package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedByCreaturesWithLessPower

val BatteringWurm = card("Battering Wurm") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 4
    toughness = 3
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1 counter on it.)\n" +
        "Creatures with power less than this creature's power can't block it."

    replacementEffect(Patterns.Mechanic.bloodthirst(1))

    staticAbility {
        ability = CantBeBlockedByCreaturesWithLessPower()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "79"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a0fb683-2e9b-465c-9fb5-2eb334c2739a.jpg"
        ruling("2006-02-01", "Battering Wurm compares each blocker's power against its own as blockers are being declared.")
    }
}
