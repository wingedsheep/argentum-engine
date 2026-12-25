package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.recover
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Icefall
 * {2}{R}{R}
 * Sorcery
 *
 * Destroy target artifact or land.
 * Recover {R}{R}
 */
val Icefall = card("Icefall") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target artifact or land.\n" +
        "Recover {R}{R} (When a creature is put into your graveyard from the battlefield, you may pay " +
        "{R}{R}. If you do, return this card from your graveyard to your hand. Otherwise, exile this card.)"

    spell {
        val permanent = target(TargetFilter.ArtifactOrLand)
        effect = Effects.Destroy(permanent)
    }

    recover(ManaCost.parse("{R}{R}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "85"
        artist = "Warren Mahy"
        flavorText = "As the Thaw met Terisiare, mountains shed their icy skins, crushing homes and hopes alike."
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cf90fc3-b08b-4261-a194-d6b06fdd59d8.jpg?1783943339"
    }
}
