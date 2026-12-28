package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChickenTroupe = card("Chicken Troupe") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Bird Performer"
    power = 2
    toughness = 2
    oracleText = "Ward {2} (Whenever this creature becomes the target of a spell or ability an opponent controls, counter it unless that player pays {2}.)\n" +
        "When Chicken Troupe enters, you get {TK}, then you may put a sticker on a nonland permanent you own."

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller) then
            Effects.PutSticker()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "133"
        artist = "Leonardo Santanna"
        flavorText = "Why did the chicken cross the park? To get to the other ride."
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d68cf6bc-3b4f-4765-87a7-f4b390d08bca.jpg?1783920557"
    }
}
