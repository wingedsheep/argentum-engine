package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming

val Portent = card("Portent") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Look at the top three cards of target player's library, then put them back in any order. You may " +
        "have that player shuffle.\n" +
        "Draw a card at the beginning of the next turn's upkeep."

    spell {
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val looked = gather(CardSource.TopOfLibrary(3, player.asPlayer))
            toLibraryTop(looked, player.asPlayer)
        } then Effects.May(Effects.ShuffleLibrary(player)) then Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            timing = DelayedTriggerTiming.NEXT_TURN,
            effect = Effects.DrawCards(1)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Liz Danforth"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e040be83-3fb5-4da5-ba7a-4923b8854b74.jpg?1783947511"
        ruling("2004-10-04", "This does not cause a player to lose if they have less than 3 cards in their library. It allows you to look at and reorder or shuffle whatever remaining cards there might be.")
    }
}
