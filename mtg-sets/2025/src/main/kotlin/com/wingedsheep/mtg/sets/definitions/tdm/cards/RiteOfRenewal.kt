package com.wingedsheep.mtg.sets.definitions.tdm.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rite of Renewal
 * {3}{G}
 * Sorcery
 * Return up to two target permanent cards from your graveyard to your hand.
 * Target player shuffles up to four target cards from their graveyard into their library.
 * Exile Rite of Renewal.
 *
 * The four cards are picked as this resolves, not as targets: a cast lists its targets flat, so a card
 * of your own could belong to either "up to" group. The graveyard is always the targeted player's.
 */
val RiteOfRenewal = card("Rite of Renewal") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Return up to two target permanent cards from your graveyard to your hand. " +
        "Target player shuffles up to four target cards from their graveyard into their library. " +
        "Exile Rite of Renewal."

    spell {
        val returned = targets(TargetFilter.PermanentInYourGraveyard, count = 2, optional = true)
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            run(Effects.ForEachTargetOf(returned, Effects.Move(EffectTarget.IterationEntity, Zone.HAND)))
            val graveyard = gather(Zone.GRAVEYARD, Player.TargetPlayer)
            val shuffled = chooseUpTo(4, from = graveyard, selectedLabel = "Shuffle into library")
            move(shuffled, CardDestination.ToZone(Zone.LIBRARY, player = Player.TargetPlayer))
            run(Effects.ShuffleLibrary(player))
        }
        selfExile()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "153"
        artist = "Gaboleps"
        flavorText = "The greatest honor a Sultai can receive is to be returned to the realm of the living."
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f737698a-d934-4851-b238-828959ef4835.jpg?1743204579"
    }
}
