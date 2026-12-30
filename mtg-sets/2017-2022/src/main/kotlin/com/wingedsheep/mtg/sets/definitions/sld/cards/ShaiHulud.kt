package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val ShaiHulud = card("Shai-Hulud") {
    manaCost = "{6}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 12
    toughness = 12
    oracleText = "Trample, indestructible\n" +
        "When this creature enters, destroy all artifacts and enchantments. For each player who controlled a permanent destroyed this way, search your library for a basic land card or a Desert card. Put those cards onto the battlefield tapped, then shuffle."

    keywords(Keyword.TRAMPLE, Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val permanents = gather(GameObjectFilter.ArtifactOrEnchantment)
            val controllers = captureControllers(permanents)
            val destroyed = moveTracked(permanents, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            val (affected) = forEachCapturedCollecting(destroyed, permanents, controllers) { listOf(storePlayer()) }

            // CR 701.23h combines all the searches before the single shuffle.
            run(Effects.If(
                condition = Conditions.CompareAmounts(affected.count, ComparisonOperator.GT, 0),
                then = Patterns.Library.searchLibrary(
                    filter = GameObjectFilter.BasicLand or GameObjectFilter.Any.withSubtype("Desert"),
                    count = affected.count,
                    destination = SearchDestination.BATTLEFIELD,
                    entersTapped = true,
                    shuffleAfter = false
                )
            ))
            run(Effects.ShuffleLibrary())
        }
        description = "When this creature enters, destroy all artifacts and enchantments. For each player who controlled a permanent " +
            "destroyed this way, search your library for a basic land card or a Desert card. Put those cards onto the battlefield tapped, then shuffle."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2920"
        artist = "Grzegorz Rutkowski"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1ad67bd-6f37-434b-b6b4-876b4c238a43.jpg?1796205057"
    }
}
