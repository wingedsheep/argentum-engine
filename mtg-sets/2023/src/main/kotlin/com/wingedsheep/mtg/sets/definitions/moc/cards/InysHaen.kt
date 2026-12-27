package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val InysHaen = card("Inys Haen") {
    colorIdentity = ""
    typeLine = "Plane — Cridhe"
    oracleText = "When you planeswalk to Inys Haen and at the beginning of your upkeep, mill three cards.\nWhen you planeswalk away from Inys Haen, each player returns all land cards from their graveyard to the battlefield tapped.\nWhenever chaos ensues, return target nonland card from your graveyard to your hand."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = Patterns.Library.mill(3)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Patterns.Library.mill(3)
    }

    triggeredAbility {
        trigger = VariantTriggers.planeswalkAway()
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.Pipeline {
                val lands = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Land))
                move(lands, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.Tapped))
            }
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val card = target(TargetFilter(GameObjectFilter.Nonland.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(card)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Aldo Domínguez"
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a9b4ba6-12cb-488c-b9d5-245e094f72c3.jpg?1783917280"
    }
}
