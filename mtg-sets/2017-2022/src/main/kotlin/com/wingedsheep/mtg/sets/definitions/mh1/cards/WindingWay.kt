package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice

val WindingWay = card("Winding Way") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose creature or land. Reveal the top four cards of your library. Put all cards of the chosen " +
        "type revealed this way into your hand and the rest into your graveyard."

    spell {
        fun reveal(type: GameObjectFilter) = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(4), revealed = true)
            val (matches, rest) = filterSplit(top, type)
            toHand(matches)
            toGraveyard(rest)
        }
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice("Creature", reveal(GameObjectFilter.Creature)),
                EffectChoice("Land", reveal(GameObjectFilter.Land))
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "193"
        artist = "Adam Paquette"
        flavorText = "Every path leads to discovery."
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e5d9776-b6ce-4ad6-8acc-69115ba5de76.jpg?1783933087"
    }
}
