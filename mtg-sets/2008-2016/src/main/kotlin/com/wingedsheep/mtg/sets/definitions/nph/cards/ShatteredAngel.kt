package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Shattered Angel
 * {3}{W}{W}
 * Creature — Phyrexian Angel
 * 3/3
 * Flying
 * Whenever a land an opponent controls enters, you may gain 3 life.
 */
val ShatteredAngel = card("Shattered Angel") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Angel"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever a land an opponent controls enters, you may gain 3 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.opponentControls()).enters()
        effect = Effects.May(Effects.GainLife(3))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/012f94e9-91cd-48da-873f-2da2b03a4965.jpg?1783941323"
    }
}
