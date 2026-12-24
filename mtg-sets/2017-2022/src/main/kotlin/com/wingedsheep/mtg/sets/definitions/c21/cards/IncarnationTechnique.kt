package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.mtg.sets.definitions.c21.demonstrate
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination

val IncarnationTechnique = card("Incarnation Technique") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Demonstrate (When you cast this spell, you may copy it. If you do, choose an opponent to also " +
        "copy it.)\n" +
        "Mill five cards, then return a creature card from your graveyard to the battlefield."

    demonstrate()

    spell {
        effect = Effects.Pipeline {
            mill(5)
            val card = chooseExactly(1, gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature))
            move(card, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Alexander Mokhov"
        flavorText = "\"Draw out your fear, but don't let it control you. You're in charge now.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/6/9655deda-f02b-47a0-89a3-2904b11b84aa.jpg?1783927597"
        ruling("2021-04-16", "You choose whether to make a copy as the demonstrate ability resolves. This happens before the original spell resolves. Your copy goes on the stack above the original spell.")
        ruling("2021-04-16", "You may choose any creature card in your graveyard, not just one that you milled this way.")
        ruling("2021-04-16", "This means that if you cast a spell with demonstrate and both you and an opponent copy it, the opponent’s copy will resolve first, then your copy will resolve, and finally the original spell will resolve.")
        ruling("2021-04-16", "If you copy a spell with demonstrate, you then immediately choose an opponent. If they copy the spell, it goes on top of the stack.")
        ruling("2021-04-16", "You choose which creature to bring back after you mill five cards.")
        ruling("2021-04-16", "If you cast the spell and choose not to copy it, no opponent will get to copy it either.")
        ruling("2021-04-16", "If the spell requires targets, you choose the target of the original spell as you cast it. If you create a copy of the spell, you may choose new targets for the copy as you create that copy. Similarly, the opponent you chose to create a copy may choose new targets for that copy as it’s created. In other words, your opponent will know the targets of your original spell and your copy when choosing the new targets, if any, for their copy.")
    }
}
