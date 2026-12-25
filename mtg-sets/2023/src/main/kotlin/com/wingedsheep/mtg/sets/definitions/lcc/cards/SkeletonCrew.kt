package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkeletonCrew = card("Skeleton Crew") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Skeleton Pirate"
    power = 3
    toughness = 3
    oracleText = "Each other creature you control that's a Skeleton or Pirate gets +1/+1.\n" +
        "Whenever one or more creature cards leave your graveyard, create a 2/2 black Skeleton Pirate " +
        "creature token. (This ability triggers only from the battlefield.)\n" +
        "{5}{B}: Return this card from your graveyard to the battlefield tapped."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter((GameObjectFilter.Creature.youControl().withSubtype("Skeleton") or GameObjectFilter.Creature.youControl().withSubtype("Pirate")), excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature).leaveYourGraveyard()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Skeleton", "Pirate"),
            colors = setOf(Color.BLACK),
            imageUri = "https://cards.scryfall.io/normal/front/2/e/2ec83fe2-173b-4aa6-bfa1-892b092bd1f6.jpg?1783913607"
        )
    }

    activatedAbility {
        cost = Costs.Mana("{5}{B}")
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.Self, tapped = true)
        activateFromZone = Zone.GRAVEYARD
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "53"
        artist = "Camille Alquier"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff4c0391-6411-4f28-93ae-5390531c3e6c.jpg?1783913918"
        ruling("2023-11-10", "If two or more creature cards leave your graveyard as a single event, Skeleton Crew's second ability will trigger once. If they leave your graveyard as separate events, it will trigger once for each event.")
        ruling("2023-11-10", "Resolving Skeleton Crew's last ability won't cause its second ability to trigger.")
    }
}
