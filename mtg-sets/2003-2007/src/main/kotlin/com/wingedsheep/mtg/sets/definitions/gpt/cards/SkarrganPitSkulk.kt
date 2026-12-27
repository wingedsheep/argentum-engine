package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedByCreaturesWithLessPower

val SkarrganPitSkulk = card("Skarrgan Pit-Skulk") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Warrior"
    power = 1
    toughness = 1
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1 counter on it.)\n" +
        "Creatures with power less than this creature's power can't block it."

    replacementEffect(Patterns.Mechanic.bloodthirst(1))

    staticAbility {
        ability = CantBeBlockedByCreaturesWithLessPower()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Liam Sharp"
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc65d7ea-e8f4-4be9-94e4-2fa2e4d83177.jpg"
        ruling("2006-02-01", "Skarrgan Pit-Skulk compares each blocker's power against its own as blockers are being declared.")
    }
}
