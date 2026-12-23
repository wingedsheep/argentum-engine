package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.mtg.sets.definitions.c21.demonstrate
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HealingTechnique = card("Healing Technique") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Demonstrate (When you cast this spell, you may copy it. If you do, choose an opponent to also " +
        "copy it. Players may choose new targets for their copies.)\n" +
        "Return target card from your graveyard to your hand. You gain life equal to that card's mana " +
        "value. Exile Healing Technique."

    demonstrate()

    spell {
        val t = target(TargetFilter.CardInGraveyard.ownedByYou())
        effect = Effects.Pipeline {
            val manaValue = storeNumber(DynamicAmounts.manaValueOf(t)).amount
            run(Effects.ReturnToHand(t))
            run(Effects.GainLife(manaValue))
        }
        selfExile()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Michele Parisi"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33897125-a1df-4d7a-a45a-9c049cb662f6.jpg?1783927590"
        ruling("2021-04-16", "You choose whether to make a copy as the demonstrate ability resolves. This happens before the original spell resolves. Your copy goes on the stack above the original spell.")
        ruling("2021-04-16", "This means that if you cast a spell with demonstrate and both you and an opponent copy it, the opponent’s copy will resolve first, then your copy will resolve, and finally the original spell will resolve.")
        ruling("2021-04-16", "If you cast the spell and choose not to copy it, no opponent will get to copy it either.")
        ruling("2021-04-16", "If you copy a spell with demonstrate, you then immediately choose an opponent. If they copy the spell, it goes on top of the stack.")
        ruling("2021-04-16", "If the spell requires targets, you choose the target of the original spell as you cast it. If you create a copy of the spell, you may choose new targets for the copy as you create that copy. Similarly, the opponent you chose to create a copy may choose new targets for that copy as it’s created. In other words, your opponent will know the targets of your original spell and your copy when choosing the new targets, if any, for their copy.")
    }
}
