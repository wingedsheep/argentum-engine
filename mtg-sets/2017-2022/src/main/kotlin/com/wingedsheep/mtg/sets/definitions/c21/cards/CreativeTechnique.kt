package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.mtg.sets.definitions.c21.demonstrate
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder

val CreativeTechnique = card("Creative Technique") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Demonstrate (When you cast this spell, you may copy it. If you do, choose an opponent to also " +
        "copy it.)\n" +
        "Shuffle your library, then reveal cards from the top of it until you reveal a nonland card. Exile " +
        "that card and put the rest on the bottom of your library in a random order. You may cast the " +
        "exiled card without paying its mana cost."

    demonstrate()

    spell {
        effect = Effects.Pipeline {
            run(Effects.ShuffleLibrary())
            val (spell, all) = gatherUntilMatch(GameObjectFilter.Nonland)
            reveal(all)
            val rest = exclude(all, spell)
            exile(spell)
            toLibraryBottom(rest, order = CardOrder.Random)
            castOneForFree(spell)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Gaboleps"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce4f0474-48dc-4310-a016-0ec21bc29efb.jpg?1783927596"
        ruling("2021-04-16", "If the spell requires targets, you choose the target of the original spell as you cast it. If you create a copy of the spell, you may choose new targets for the copy as you create that copy. Similarly, the opponent you chose to create a copy may choose new targets for that copy as it's created. In other words, your opponent will know the targets of your original spell and your copy when choosing the new targets, if any, for their copy.")
        ruling("2021-04-16", "If you cast the spell and choose not to copy it, no opponent will get to copy it either.")
        ruling("2021-04-16", "This means that if you cast a spell with demonstrate and both you and an opponent copy it, the opponent's copy will resolve first, then your copy will resolve, and finally the original spell will resolve.")
        ruling("2021-04-16", "You choose whether to make a copy as the demonstrate ability resolves. This happens before the original spell resolves. Your copy goes on the stack above the original spell.")
        ruling("2021-04-16", "If you copy a spell with demonstrate, you then immediately choose an opponent. If they copy the spell, it goes on top of the stack.")
    }
}
