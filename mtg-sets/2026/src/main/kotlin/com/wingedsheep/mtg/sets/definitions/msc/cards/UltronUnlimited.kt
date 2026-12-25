package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val UltronUnlimited = card("Ultron, Unlimited") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Artifact Creature — Robot Villain"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever Ultron attacks, he connives. (Draw a card, then discard a card. If you discarded a " +
        "nonland card, put a +1/+1 counter on this creature.)\n" +
        "Whenever a creature you control connives, you may pay {1}. If you do, create a 2/2 colorless " +
        "Robot Villain artifact creature token."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Connive()
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).connives()
        effect = Effects.MayPay(ManaCost.parse("{1}"),
            Effects.CreateToken(
                power = 2, toughness = 2, count = 1,
                creatureTypes = setOf("Robot", "Villain"),
                artifactToken = true,
                imageUri = "https://cards.scryfall.io/normal/front/9/5/957221ab-3614-446c-b436-f4f620d91a9c.jpg?1783902796"
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Nathaniel Himawan"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf5b410f-d6cb-4a74-a975-372975cf21f6.jpg?1783903261"
    }
}
