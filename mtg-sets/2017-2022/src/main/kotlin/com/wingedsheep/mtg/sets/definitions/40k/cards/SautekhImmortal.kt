package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.references.Player

val SautekhImmortal = card("Sautekh Immortal") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "Elite Troops — This creature enters with a +1/+1 counter on it for each creature that died this " +
        "turn."

    keywords(Keyword.FLASH)

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.creaturesDiedThisTurn(Player.Each)))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54★"
        artist = "Games Workshop"
        flavorText = "\"Nothing clears a battlefield like a Deathstrike missile. Wait. Is something moving out there?\"\n—Commander Zander At'lan, Tallarn 115th Armoured Regiment"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5c6995e-30b9-4bc1-89ec-f179b7de2e14.jpg?1783920909"
    }
}
