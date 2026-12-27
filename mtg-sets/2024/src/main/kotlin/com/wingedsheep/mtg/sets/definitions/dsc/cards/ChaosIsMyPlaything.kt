package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val ChaosIsMyPlaything = card("Chaos Is My Plaything") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, for each opponent, exile target permanent that player controls. Then each player reveals cards from the top of their library until they reveal a permanent card, puts it onto the battlefield, and puts the rest on the bottom of their library in a random order."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        targets(
            TargetFilter.PermanentOpponentControls,
            ownerDistribution = OwnerDistribution.EXACTLY_ONE,
            distributeByController = true
        )
        effect = Effects.Pipeline {
            exile(gather(CardSource.ChosenTargets))
            val (permanents, rest) = forEachPlayerCollecting(Player.ActivePlayerFirst) {
                val (hit, cards) = gatherUntilMatch(GameObjectFilter.Permanent)
                reveal(cards)
                listOf(hit, exclude(cards, hit))
            }
            move(permanents, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "329"
        artist = "Alix Branwyn"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9aca80a4-8973-412c-8f9e-7f66cf51bef5.jpg?1783909562"
    }
}
