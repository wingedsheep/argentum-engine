package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.OwnerDistribution

val AssimilateTheWounded = card("Assimilate the Wounded") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "For each opponent, assimilate up to one target creature card from that player's graveyard that " +
        "was put there from the battlefield this turn. (Put it onto the battlefield under your control " +
        "with a +1/+1 counter. It's a Borg artifact creature and loses all other creature types.)"

    spell {
        targets(
            TargetFilter(GameObjectFilter.Creature.putIntoGraveyardFromBattlefieldThisTurn().ownedByOpponent(), zone = Zone.GRAVEYARD),
            ownerDistribution = OwnerDistribution.UP_TO_ONE
        )
        effect = Effects.ForEachTarget(Effects.Assimilate(EffectTarget.ContextTarget(0), fromZone = Zone.GRAVEYARD))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Bryan Sola"
        flavorText = "Nanoprobes subvert the will to the Collective even before the first implant is added."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16cb0526-7623-4d02-97d4-b87021d5efc4.jpg?1793020952"
        ruling("2026-10-07", "The assimilated creature or creature card loses any other creature types it has, but it keeps any other supertypes, types, and subtypes it has. For example, if a Dryad Arbor (a Land Creature – Forest Dryad) is assimilated, it will be an Artifact Land Creature – Forest Borg.")
    }
}
