package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PulsemageAdvocate = card("Pulsemage Advocate") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 3
    oracleText = "{T}: Return three target cards from an opponent's graveyard to their hand. Return target creature card from your graveyard to the battlefield."

    activatedAbility {
        cost = Costs.Tap
        val cards = targets(
            TargetFilter(GameObjectFilter.Any.ownedByOpponent(), zone = Zone.GRAVEYARD),
            count = 3,
            sameOwner = true,
        )
        val creature = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.ForEachTargetOf(cards, Effects.ReturnToHandFromGraveyard(EffectTarget.IterationEntity)) then
            Effects.PutOntoBattlefieldFromGraveyard(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Jeff Easley"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0dce0e8f-9ad6-42b6-af61-c883613efc97.jpg"
        ruling("2004-10-04", "To activate this ability, choose three cards in a single opponent’s graveyard and a creature card in your own graveyard.")
    }
}
