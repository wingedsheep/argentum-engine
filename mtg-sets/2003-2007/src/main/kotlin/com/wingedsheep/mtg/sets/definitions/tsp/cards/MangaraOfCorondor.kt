package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

/**
 * Mangara of Corondor — Time Spiral #28
 * {1}{W}{W} · Legendary Creature — Human Wizard · 1/1 · Rare
 *
 * {T}: Exile Mangara and target permanent.
 *
 * Both are gathered from the battlefield as one group and exiled in one simultaneous move.
 * `sourceItself()` matches only the very object that activated the ability, so a Mangara that has
 * left (or left and come back as a new object) is simply not in the group and the target is still
 * exiled. An illegal target stops the whole ability from resolving, so Mangara stays.
 */
val MangaraOfCorondor = card("Mangara of Corondor") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{T}: Exile Mangara and target permanent."

    activatedAbility {
        cost = Costs.Tap
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.Pipeline {
            val both = gather(
                GameObjectFilter.Any.sourceItself() or
                    GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(permanent))
            )
            exile(both)
        }
        description = "{T}: Exile Mangara and target permanent."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"I have been brought to this place and I cannot leave. I may be free of the amber, but I am still in prison.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a785b66c-c5a4-4520-a9fa-aa199f7f56e5.jpg?1783943252"
        ruling("2021-03-19", "If the target permanent is an illegal target by the time Mangara's ability tries to resolve, the ability doesn't resolve. You don't exile Mangara.")
        ruling("2021-03-19", "If Mangara leaves the battlefield before its ability resolves, the target permanent is still exiled. Mangara won't be exiled from the zone it's in.")
    }
}
