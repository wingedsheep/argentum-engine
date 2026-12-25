package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ZoneChangeCause

val Metrognome = card("Metrognome") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When a spell or ability an opponent controls causes you to discard this card, create four 1/1 " +
        "colorless Gnome artifact creature tokens.\n" +
        "{4}, {T}: Create a 1/1 colorless Gnome artifact creature token."

    triggeredAbility {
        trigger = Triggers.self.isDiscarded(cause = ZoneChangeCause.DiscardedByOpponentEffect)
        triggerZone = Zone.GRAVEYARD
        effect = Effects.CreateToken(
            count = 4,
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Gnome"),
            artifactToken = true
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.CreateToken(
            count = 1,
            power = 1,
            toughness = 1,
            creatureTypes = setOf("Gnome"),
            artifactToken = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "301"
        artist = "Jeff Laubenstein"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d71f153d-2d07-4a8a-b725-747bb96afe00.jpg?1783946304"
    }
}
