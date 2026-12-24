package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.returnWithUnearthRiders
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MoiraAndTeshar = card("Moira and Teshar") {
    manaCost = "{3}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Phyrexian Spirit Bird"
    power = 4
    toughness = 5
    oracleText = "Flying\n" +
        "Whenever you cast a historic spell, return target nonland permanent card from your graveyard to " +
        "the battlefield. It gains haste. Exile it at the beginning of the next end step. If it would " +
        "leave the battlefield, exile it instead of putting it anywhere else. (Artifacts, legendaries, and " +
        "Sagas are historic.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Historic)
        val t = target(TargetFilter(GameObjectFilter.NonlandPermanent.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.returnWithUnearthRiders(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Josh Hass"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19d0acaa-bfbf-4155-a9b0-5b39c3c87361.jpg?1783917293"
    }
}
