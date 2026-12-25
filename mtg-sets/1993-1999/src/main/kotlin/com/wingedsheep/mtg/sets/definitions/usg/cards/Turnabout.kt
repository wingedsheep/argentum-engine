package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice

val Turnabout = card("Turnabout") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose artifact, creature, or land. Tap all untapped permanents of the chosen type target player " +
        "controls, or untap all tapped permanents of that type that player controls."

    spell {
        val player = target(Targets.Player)
        fun turn(filter: GameObjectFilter) = Effects.Pipeline {
            val permanents = gather(filter, player = player.asPlayer)
            run(Effects.ChooseAction(listOf(
                EffectChoice("Tap", Effects.TapCollection(permanents)),
                EffectChoice("Untap", Effects.TapCollection(permanents, tap = false))
            )))
        }
        effect = Effects.ChooseAction(listOf(
            EffectChoice("Artifact", turn(GameObjectFilter.Artifact)),
            EffectChoice("Creature", turn(GameObjectFilter.Creature)),
            EffectChoice("Land", turn(GameObjectFilter.Land))
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Heather Hudson"
        flavorText = "The best cure for a big ego is a little failure."
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52000066-a8cd-418f-98d2-30354b959b32.jpg?1783946353"
        ruling("2022-12-08", "You decide on resolution if you are tapping or untapping, and which kind of permanent you are affecting.")
    }
}
