package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val NantukoTracer = card("Nantuko Tracer") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect Druid"
    power = 2
    toughness = 1
    oracleText = "When this creature enters, you may put target card from a graveyard on the bottom of its owner's library."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val card = target(TargetFilter.CardInGraveyard)
        effect = Effects.May(
            Effects.Move(card, Zone.LIBRARY, placement = ZonePlacement.Bottom, fromZone = Zone.GRAVEYARD),
            descriptionOverride = "You may put that card on the bottom of its owner's library.",
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16b93c93-5944-4289-bc5a-30b6e73b0dfd.jpg"
    }
}
