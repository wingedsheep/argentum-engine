package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VictorTimelyWilyTycoon = card("Victor Timely, Wily Tycoon") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Artificer Villain"
    power = 3
    toughness = 4
    oracleText = "When Victor Timely enters, you may cast target artifact, instant, or sorcery card with mana value " +
        "4 or less from your graveyard without paying its mana cost. If that spell would be put into your " +
        "graveyard, exile it instead."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter((GameObjectFilter.Artifact or GameObjectFilter.InstantOrSorcery).manaValueAtMost(4).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.Pipeline {
            val card = gather(CardSource.ChosenTargets)
            run(Effects.May(Effects.CastFromCollectionWithoutPayingCost(
                card, insteadOfGraveyard = AfterResolveDestination.EXILE
            )))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "642"
        artist = "Mintautas Šukys"
        flavorText = "\"No time like the present. No present like the future.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60178b2b-a049-4254-b754-b56910cece84.jpg?1783903068"
    }
}
