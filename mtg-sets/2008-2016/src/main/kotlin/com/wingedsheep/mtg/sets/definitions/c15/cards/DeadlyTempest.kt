package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeadlyTempest = card("Deadly Tempest") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures. Each player loses life equal to the number of creatures they controlled " +
        "that were destroyed this way."

    spell {
        effect = Effects.Pipeline {
            val creatures = gather(GroupFilter.AllCreatures)
            val controllers = captureControllers(creatures)
            val destroyed = moveTracked(creatures, CardDestination.ToZone(Zone.GRAVEYARD), moveType = MoveType.Destroy)
            forEachCaptured(destroyed, creatures, controllers) { count ->
                run(Effects.LoseLife(count.amount, EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Cliff Childs"
        flavorText = "When the winds blow out of the abyss, death is the only harvest."
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b9ca2810-3c1b-43cf-af1e-078015bf3492.jpg?1783938113"
        ruling("2015-11-04", "Creatures that aren’t destroyed this way (perhaps because they regenerated or have indestructible) don’t count toward the life lost.")
    }
}
