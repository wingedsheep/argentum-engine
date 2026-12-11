package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Earthbrawn
 * {1}{G}
 * Instant
 *
 * Target creature gets +3/+3 until end of turn.
 * Reinforce 1—{1}{G} ({1}{G}, Discard this card: Put a +1/+1 counter on target creature.)
 *
 * Reinforce is the Burrenton Bombardier shape: an activated ability from hand with [Costs.DiscardSelf].
 */
val Earthbrawn = card("Earthbrawn") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +3/+3 until end of turn.\n" +
        "Reinforce 1—{1}{G} ({1}{G}, Discard this card: Put a +1/+1 counter on target creature.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(3, 3, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.DiscardSelf)
        activateFromZone = Zone.HAND
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        description = "Reinforce 1—{1}{G}: Put a +1/+1 counter on target creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "119"
        artist = "Kev Walker"
        flavorText = "Gremil finally felt in touch with nature—and felt a need to share the experience with others."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/478208df-9776-4354-b8a9-8da16ae1f50a.jpg?1783942780"
    }
}
