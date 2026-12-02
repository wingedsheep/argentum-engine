package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Life's Finale — New Phyrexia #65
 * {4}{B}{B} · Sorcery
 *
 * The caster sees the whole library while searching, but can only take creature cards.
 */
val LifesFinale = card("Life's Finale") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures, then search target opponent's library for up to three creature cards and put them into their graveyard. Then that player shuffles."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.DestroyAll(GameObjectFilter.Creature) then
            Effects.Pipeline {
                val searchable = gather(
                    CardSource.FromZone(Zone.LIBRARY, opponent.asPlayer),
                    search = true
                )
                val found = chooseUpTo(
                    3,
                    from = searchable,
                    filter = GameObjectFilter.Creature,
                    prompt = "Choose up to three creature cards to put into their owner's graveyard",
                    selectedLabel = "Put into graveyard",
                    showAllCards = true
                )
                toGraveyard(found, opponent.asPlayer)
                run(Effects.ShuffleLibrary(opponent))
            }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Svetlin Velinov"
        flavorText = "The feeble resistance of the flesh is over. Phyrexia spreads its shadow over all."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffd3fbd2-87c7-4f08-baaa-91d61c1114da.jpg?1783941312"
    }
}
