package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RevivalExperiment = card("Revival Experiment") {
    manaCost = "{4}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Sorcery"
    oracleText = "For each permanent type, return up to one card of that type from your graveyard to the " +
        "battlefield. You lose 3 life for each card returned this way. Exile Revival Experiment."

    spell {
        effect = Effects.Pipeline {
            val permanents = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Permanent)
            var remaining = permanents
            for (type in Filters.PermanentTypes) {
                val choice = chooseUpTo(1, remaining, filter = type, prompt = "Return up to one ${type.description} card")
                remaining = exclude(remaining, choice)
            }
            val chosen = exclude(permanents, remaining)
            val returned = moveTracked(chosen, CardDestination.ToZone(Zone.BATTLEFIELD))
            run(Effects.LoseLife(returned.count * 3, EffectTarget.Controller))
        }
        selfExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "74"
        artist = "Jeremy Wilson"
        flavorText = "What goes into the vivipods never quite matches what comes out."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd50007c-5883-4f0c-80c3-41f13f463908.jpg?1783927585"
        ruling("2021-04-16", "The permanent types are artifact, creature, enchantment, land, and planeswalker. Things like “legendary” or “snow” are supertypes, not types.")
        ruling("2021-04-16", "The cards you return are chosen as Revival Experiment resolves. No player can respond to those choices.")
    }
}
