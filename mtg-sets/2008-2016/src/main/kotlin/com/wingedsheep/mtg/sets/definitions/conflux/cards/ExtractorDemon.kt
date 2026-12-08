package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Extractor Demon
 * {4}{B}{B}
 * Creature — Demon
 * 5/5
 * Flying
 * Whenever another creature leaves the battlefield, you may have target player mill two cards.
 * Unearth {2}{B}
 */
val ExtractorDemon = card("Extractor Demon") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Demon"
    power = 5
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever another creature leaves the battlefield, you may have target player mill two cards.\n" +
        "Unearth {2}{B} ({2}{B}: Return this card from your graveyard to the battlefield. It gains haste. " +
        "Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).leaves()
        optional = true
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(2, player)
        description = "Whenever another creature leaves the battlefield, you may have target player mill two cards."
    }

    unearth("{2}{B}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd7a382a-04ef-49d1-8cd6-1f587faa43cd.jpg?1783942484"
    }
}
