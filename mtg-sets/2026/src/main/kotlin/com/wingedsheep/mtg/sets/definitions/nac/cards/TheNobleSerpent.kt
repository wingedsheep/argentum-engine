package com.wingedsheep.mtg.sets.definitions.nac.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TheNobleSerpent = card("The Noble Serpent") {
    manaCost = "{5}{B}{G}{U}"
    colorIdentity = "UBG"
    typeLine = "Legendary Creature — Serpent Noble"
    power = 7
    toughness = 9
    oracleText = "At the beginning of your first upkeep, if The Noble Serpent is in your command zone, mill four " +
        "cards.\n" +
        "At the beginning of your end step, return target sea monster creature card from your graveyard to " +
        "the battlefield. (Krakens, Leviathans, Octopuses, Serpents, and Whales are sea monsters.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOfFirstUpkeep()
        triggerZone = Zone.COMMAND
        interveningIf = Conditions.SourceInZone(Zone.COMMAND)
        effect = Patterns.Library.mill(4)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val monster = target(
            TargetFilter(
                GameObjectFilter.Creature.withAnyOfSubtypes(Subtype.SEA_MONSTER_TYPES).ownedByYou(),
                zone = Zone.GRAVEYARD
            )
        )
        effect = Effects.PutOntoBattlefieldFromGraveyard(monster)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "6"
        artist = "John Tedrick"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1510c0a-30d8-48b3-857f-6214f5e0efaf.jpg?1796855911"
    }
}
