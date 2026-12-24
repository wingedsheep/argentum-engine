package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AberrantReturn = card("Aberrant Return") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Put one, two, or three target creature cards from graveyards onto the battlefield under your " +
        "control. Each of them enters with an additional -1/-1 counter on it."

    spell {
        targets(TargetFilter.CreatureInGraveyard, count = 3, minCount = 1)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.ChosenTargets)
            move(creatures, CardDestination.ToZone(Zone.BATTLEFIELD), addCounterType = CounterType.MINUS_ONE_MINUS_ONE)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Aaron Miller"
        flavorText = "Shadowmoor is rife with wild magic—powerful but as volatile as the plane itself."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a27a3d4b-caa7-4c5e-b1f3-aa607d3b157d.jpg?1783904606"
    }
}
