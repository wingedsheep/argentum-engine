package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val StreamOfThought = card("Stream of Thought") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target player mills four cards. You shuffle up to four cards from your graveyard into your library.\n" +
        "Replicate {2}{U}{U} (When you cast this spell, copy it for each time you paid its replicate cost. You may choose new targets for the copies.)"

    keywordAbility(KeywordAbility.replicate("{2}{U}{U}"))

    spell {
        val t = target(Targets.Player)
        effect = Patterns.Library.mill(4, t) then Effects.Pipeline {
            val chosen = chooseUpTo(4, from = gather(Zone.GRAVEYARD))
            move(chosen, CardDestination.ToZone(Zone.LIBRARY, Player.You))
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "Seb McKinnon"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b75bef5-a039-4edf-8e43-56b8d089605e.jpg?1783933137"
        ruling("2019-06-14", "Stream of Thought is still on the stack while you choose cards in your graveyard to shuffle into your library. It can’t shuffle itself into your library.")
        ruling("2019-06-14", "You choose which cards to shuffle into your library while Stream of Thought is resolving. If you target yourself with Stream of Thought, you may choose any of the four cards that you put into your graveyard or any cards that were there before.")
        ruling("2019-06-14", "If you replicate Stream of Thought, the copies resolve before the original spell, so they can’t shuffle Stream of Thought into your library.")
        ruling("2019-06-14", "You’ll copy Stream of Thought for each time you paid its replicate cost, even if it’s countered.")
        ruling("2019-06-14", "The copies that replicate creates are created on the stack, so they’re not “cast.” Abilities that trigger when a player casts a spell won’t trigger.")
    }
}
