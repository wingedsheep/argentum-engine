package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells

val TheFifteenthDoctor = card("The Fifteenth Doctor") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Time Lord Doctor"
    power = 3
    toughness = 3
    oracleText = "Whenever The Fifteenth Doctor enters or attacks, mill three cards. You may put an artifact card with mana value 2 or 3 from among them into your hand.\n" +
        "The first nonartifact spell you cast each turn has improvise. (Your artifacts can help cast that spell. Each artifact you tap after you're done activating mana abilities pays for {1}.)"

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.Pipeline {
            val milled = mill(3)
            val artifact = chooseUpTo(
                1, from = milled, filter = GameObjectFilter.Artifact.manaValueAtLeast(2).manaValueAtMost(3),
                showAllCards = true, prompt = "You may put an artifact with mana value 2 or 3 into your hand",
                selectedLabel = "Put in hand", remainderLabel = "Leave in graveyard"
            )
            toHand(artifact)
        }
    }

    staticAbility {
        ability = GrantKeywordToOwnSpells(
            keyword = Keyword.IMPROVISE, spellFilter = GameObjectFilter.Any.nonartifact(), firstEachTurn = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1584"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/530a26f1-cf7a-4e56-886b-6799b057c739.jpg?1783913390"
    }
}
