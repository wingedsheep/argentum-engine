package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GroveOfTheDreampods = card("Grove of the Dreampods") {
    colorIdentity = ""
    typeLine = "Plane — Fabacin"
    oracleText = "When you planeswalk to Grove of the Dreampods and at the beginning of your upkeep, reveal cards from the top of your library until you reveal a creature card. Put that card onto the battlefield and the rest on the bottom of your library in a random order.\nWhenever chaos ensues, return target creature card from your graveyard to the battlefield."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        effect = Effects.Pipeline {
            val (creature, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
            reveal(revealed)
            move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
            val rest = filter(revealed, GameObjectFilter.Noncreature)
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val (creature, revealed) = gatherUntilMatch(GameObjectFilter.Creature)
            reveal(revealed)
            move(creature, CardDestination.ToZone(Zone.BATTLEFIELD))
            val rest = filter(revealed, GameObjectFilter.Noncreature)
            toLibraryBottom(rest, order = CardOrder.Random)
        }
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.PutOntoBattlefieldFromGraveyard(target(TargetFilter.CreatureInYourGraveyard))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "145"
        artist = "Erica Yang"
        imageUri = "https://cards.scryfall.io/normal/front/c/2/c2cd3e28-cc48-416d-83d2-74208d2f4aa9.jpg?1783917225"
        ruling("2012-06-01", "If you don't reveal any creature cards from your library, you'll put the cards from your library on the bottom of your library in a random order. Essentially, this will shuffle your library, although you are not shuffling it for purposes of effects that care about a player shuffling a library.")
        ruling("2012-06-01", "Both abilities are mandatory. You must put the creature card onto the battlefield, even if you don't want to.")
    }
}
