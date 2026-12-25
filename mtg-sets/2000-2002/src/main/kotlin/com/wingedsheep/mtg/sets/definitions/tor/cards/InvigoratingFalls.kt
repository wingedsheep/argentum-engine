package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Invigorating Falls — Torment #128
 * {2}{G}{G} · Sorcery
 *
 * You gain life equal to the number of creature cards in all graveyards.
 */
val InvigoratingFalls = card("Invigorating Falls") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "You gain life equal to the number of creature cards in all graveyards."

    spell {
        effect = Effects.GainLife(DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec74e797-390e-4ebd-a53b-098ef3edd7d1.jpg?1783945142"
    }
}
