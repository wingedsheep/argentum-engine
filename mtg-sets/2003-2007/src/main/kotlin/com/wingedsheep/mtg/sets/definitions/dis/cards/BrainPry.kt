package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.Chooser

val BrainPry = card("Brain Pry") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose a nonland card name. Target player reveals their hand. That player discards a card with that name. If they can't, you draw a card."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val name = chooseCardName(pool = CardNamePool.NONLAND)
            val hand = gather(Zone.HAND, t.asPlayer)
            reveal(hand)
            val matches = filter(hand, GameObjectFilter.Any.namedFromVariable(name))
            ifNotEmpty(matches) {
                val card = chooseExactly(1, matches, chooser = Chooser.TargetPlayer)
                discard(card, t.asPlayer)
            } orElse {
                run(Effects.DrawCards(1))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Jim Nelson"
        flavorText = "To the Rakdos, the fun is in the shakedown. The loot is usually discarded."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/ca65692f-fabc-4b56-a0f6-d623ed069cb8.jpg?1783943434"
        ruling("2006-05-01", "You name the card during Brain Pry’s resolution, then the player reveals their hand and discards if appropriate. There is no way for the player to do anything between you naming the card and the player discarding.")
        ruling("2014-02-01", "If you target yourself with this spell, you must reveal your entire hand to the other players just as any other player would.")
    }
}
