package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinWelder = card("Goblin Welder") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Artificer"
    power = 1
    toughness = 1
    oracleText = "{T}: Choose target artifact a player controls and target artifact card in that player's " +
        "graveyard. If both targets are still legal as this ability resolves, that player simultaneously " +
        "sacrifices the artifact and returns the artifact card to the battlefield."

    activatedAbility {
        cost = Costs.Tap
        val artifact = target(TargetFilter.Artifact)
        val controller = EffectTarget.TargetController
        val card = target(TargetFilter(GameObjectFilter.Artifact.ownedBy(controller), zone = Zone.GRAVEYARD))
        effect = Effects.If(
            Conditions.All(
                Conditions.TargetMatchesFilter(GameObjectFilter.Artifact, artifact),
                Conditions.TargetMatchesFilter(GameObjectFilter.Artifact, card)
            ),
            Effects.SacrificeTarget(artifact, sacrificedByItsController = true) then
                Effects.Move(card, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD, controllerOverride = controller)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Scott M. Fischer"
        flavorText = "\"I wrecked your metal guy, boss. But look! I made you an ashtray.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/1/6171e136-1167-4329-acb2-6853d3a814e5.jpg?1783946236"
        ruling("2008-08-01", "As the new wording makes clear, both targets must still be legal as the ability resolves in order for it to do anything. If either one or both has become illegal, nothing gets sacrificed and nothing gets returned to the battlefield.")
    }
}
