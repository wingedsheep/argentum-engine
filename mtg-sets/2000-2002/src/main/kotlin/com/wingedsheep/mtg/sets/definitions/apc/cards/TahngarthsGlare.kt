package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val TahngarthsGlare = card("Tahngarth's Glare") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Look at the top three cards of target opponent's library, then put them back in any order. That " +
        "player looks at the top three cards of your library, then puts them back in any order."

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val theirs = gather(CardSource.TopOfLibrary(3, t.asPlayer))
            toLibraryTop(theirs, player = t.asPlayer)
        } then Effects.ForEachPlayer(t.asPlayer, Effects.Pipeline {
            val ours = gather(CardSource.TopOfLibrary(3, Player.ControllerOfSource))
            toLibraryTop(ours, player = Player.ControllerOfSource)
        })
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "70"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/442a4331-99ce-405e-b261-19b7f3375ddf.jpg?1783945343"
    }
}
