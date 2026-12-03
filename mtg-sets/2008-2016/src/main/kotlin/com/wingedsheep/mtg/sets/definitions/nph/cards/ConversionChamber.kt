package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Conversion Chamber
 * {3}
 * Artifact
 * {2}, {T}: Exile target artifact card from a graveyard. Put a charge counter on this artifact.
 * {2}, {T}, Remove a charge counter from this artifact: Create a 3/3 colorless Phyrexian Golem
 * artifact creature token.
 *
 * "a graveyard" is any player's, so the target filter carries no owner predicate. The first ability
 * has a single target, so if that card has left the graveyard the ability doesn't resolve and no
 * charge counter is put on the Chamber.
 */
val ConversionChamber = card("Conversion Chamber") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Exile target artifact card from a graveyard. Put a charge counter on this artifact.\n" +
        "{2}, {T}, Remove a charge counter from this artifact: Create a 3/3 colorless Phyrexian Golem artifact creature token."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val artifact = target(TargetFilter(GameObjectFilter.Artifact, zone = Zone.GRAVEYARD))
        effect = Effects.Exile(artifact, fromZone = Zone.GRAVEYARD) then
            Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
        description = "{2}, {T}: Exile target artifact card from a graveyard. Put a charge counter on this artifact."
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.Tap,
            Costs.RemoveCounterFromSelf(CounterType.CHARGE, 1)
        )
        effect = Effects.CreateToken(
            power = 3,
            toughness = 3,
            creatureTypes = setOf("Phyrexian", "Golem"),
            artifactToken = true
        )
        description = "{2}, {T}, Remove a charge counter from this artifact: Create a 3/3 colorless Phyrexian Golem artifact creature token."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Anthony Francisco"
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14d5a8f3-05b6-4bb7-bbe1-e753e22cbb50.jpg?1783941296"

        ruling(
            "2011-06-01",
            "If the targeted artifact card is no longer in the graveyard when the first ability tries to " +
                "resolve, it won't resolve and none of its effects will happen. You won't put a charge " +
                "counter on Conversion Chamber."
        )
    }
}
