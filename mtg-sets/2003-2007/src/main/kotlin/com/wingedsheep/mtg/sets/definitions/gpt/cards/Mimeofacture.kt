package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val Mimeofacture = card("Mimeofacture") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Replicate {3}{U} (When you cast this spell, copy it for each time you paid its replicate cost. You may choose new targets for the copies.)\n" +
        "Choose target permanent an opponent controls. Search that player's library for a card with the same name and put it onto the battlefield under your control. Then that player shuffles."

    keywordAbility(KeywordAbility.replicate("{3}{U}"))

    spell {
        val permanent = target(TargetFilter.PermanentOpponentControls)
        val opponent = Player.ControllerOf("target permanent", permanent)
        effect = Effects.Pipeline {
            val searched = storePlayer(opponent)
            val matches = gather(
                CardSource.FromZone(Zone.LIBRARY, opponent, GameObjectFilter.Permanent.sharingNameWith(permanent)),
                search = true,
            )
            val copy = chooseUpTo(1, matches, prompt = "Search for a card with the same name as the target")
            move(copy, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.ShuffleLibrary(searched.asTarget))
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f4ada33a-5b7c-426a-8416-4ce01bccaa5c.jpg"
    }
}
