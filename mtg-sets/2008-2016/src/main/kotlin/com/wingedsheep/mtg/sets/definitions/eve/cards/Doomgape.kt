package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Doomgape — Eventide #120 (canonical printing)
 * {4}{B/G}{B/G}{B/G} · Creature — Elemental · 10/10
 *
 * Trample
 * At the beginning of your upkeep, sacrifice a creature. You gain life equal to that creature's
 * toughness.
 *
 * Grab the Reins' sacrifice-then-read shape: [Effects.SacrificeOwn] records the sacrificed
 * creature's last-known snapshot, and [DynamicAmounts.sacrificedToughness] reads its toughness as
 * it last existed on the battlefield. Doomgape is itself a legal choice — with no other creature
 * it must sacrifice itself and you gain 10 (the 2008-08-01 ruling).
 */
val Doomgape = card("Doomgape") {
    manaCost = "{4}{B/G}{B/G}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Elemental"
    power = 10
    toughness = 10
    oracleText = "Trample\n" +
        "At the beginning of your upkeep, sacrifice a creature. You gain life equal to that creature's toughness."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.SacrificeOwn(GameObjectFilter.Creature) then
            Effects.GainLife(DynamicAmounts.sacrificedToughness(0))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "120"
        artist = "Dave Allsop"
        flavorText = "It eats and eats until the juiciest morsel it can find is itself."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/173fd1c6-ffd9-424f-ad65-90b193edbe00.jpg?1783942668"
        ruling(
            "2008-08-01",
            "If you have no other creatures to sacrifice, you'll have to sacrifice Doomgape itself. " +
                "You'll gain life equal to its toughness."
        )
    }
}
