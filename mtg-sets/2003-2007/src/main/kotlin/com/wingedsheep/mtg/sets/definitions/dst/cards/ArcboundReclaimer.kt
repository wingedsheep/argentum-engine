package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArcboundReclaimer = card("Arcbound Reclaimer") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 0
    toughness = 0
    oracleText = "Remove a +1/+1 counter from this creature: Put target artifact card from your graveyard on top of " +
        "your library.\n" +
        "Modular 2 (This creature enters with two +1/+1 counters on it. When it dies, you may put its " +
        "+1/+1 counters on target artifact creature.)"

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        val t = target(TargetFilter(GameObjectFilter.Artifact.ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.PutOnTopOfLibrary(t)
    }

    modular(2)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Jon Foster"
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3e4c5228-1dff-4df0-9d14-f8103364c701.jpg?1783944429"
        ruling("2006-09-25", "If this creature gets enough -1/-1 counters put on it to cause its toughness to be 0 or less (or the damage marked on it to be lethal), modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
    }
}
