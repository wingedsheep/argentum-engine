package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost

val PharaohRamaTut = card("Pharaoh Rama-Tut") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Noble Villain"
    power = 4
    toughness = 4
    oracleText = "Ward {2} (Whenever this creature becomes the target of a spell or ability an opponent controls, " +
        "counter it unless that player pays {2}.)\n" +
        "Whenever you cast a noncreature spell, Pharaoh Rama-Tut connives. (Draw a card, then discard a " +
        "card. If you discarded a nonland card, put a +1/+1 counter on this creature.)"

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
        effect = Effects.Connive()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "634"
        artist = "Anastasia Balakchina"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96b699c8-f014-4eb7-9345-ed158beb91f6.jpg?1783903070"
    }
}
