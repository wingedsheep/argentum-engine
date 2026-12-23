package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AudaciousReshapers = card("Audacious Reshapers") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Artificer"
    power = 3
    toughness = 3
    oracleText = "{T}, Sacrifice an artifact: Reveal cards from the top of your library until you reveal an " +
        "artifact card. Put that card onto the battlefield and the rest on the bottom of your library in a " +
        "random order. This creature deals damage to you equal to the number of cards revealed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Artifact))
        effect = Effects.Pipeline {
            val (artifact, all) = gatherUntilMatch(GameObjectFilter.Artifact)
            reveal(all)
            val rest = exclude(all, artifact)
            move(artifact, CardDestination.ToZone(Zone.BATTLEFIELD))
            toLibraryBottom(rest, order = CardOrder.Random)
            run(Effects.DealDamage(all.count, EffectTarget.Controller))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Justyna Dura"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec593c8a-b5ef-45a1-ac19-45937a876038.jpg?1783927595"
    }
}
