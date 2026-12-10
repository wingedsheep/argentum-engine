package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Heritage Druid — Morningtide #126
 * {G} · Creature — Elf Druid · 1/1
 *
 * Tap three untapped Elves you control: Add {G}{G}{G}.
 *
 * "Elves" names the subtype, not the card type, so the cost taps Elf *permanents*. With no {T} in
 * the cost, summoning-sick Elves — the Druid included — can pay it (ruling).
 */
val HeritageDruid = card("Heritage Druid") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf Druid"
    power = 1
    toughness = 1
    oracleText = "Tap three untapped Elves you control: Add {G}{G}{G}."

    activatedAbility {
        cost = Costs.TapPermanents(3, GameObjectFilter.Permanent.withSubtype(Subtype.ELF))
        effect = Effects.AddMana(Color.GREEN, 3)
        manaAbility = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Larry MacDougall"
        flavorText = "\"Study the great spirits of our age and those of the past. Prune secrets from " +
            "the branching traceries of our lineage.\"\n—Twila, Gilt-Leaf archdruid"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a726acbd-724e-46c5-a4cf-4aee7c2abb16.jpg"
        ruling(
            "2016-06-08",
            "Since Heritage Druid's activated ability doesn't have a tap symbol in its cost, you can " +
                "tap creatures that haven't been under your control since your most recent turn began " +
                "(including Heritage Druid itself) to pay the cost."
        )
    }
}
