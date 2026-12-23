package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AzoriusHerald = card("Azorius Herald") {
    manaCost = "{2}{W}"
    colorIdentity = "WU"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 1
    oracleText = "This creature can't be blocked.\n" +
        "When this creature enters, you gain 4 life.\n" +
        "When this creature enters, sacrifice it unless {U} was spent to cast it."

    staticAbility {
        ability = CantBeBlocked()
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(4)
    }

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.Not(Conditions.ManaSpentToCastIncludes(requiredBlue = 1))
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Justin Sweet"
        flavorText = "\"As peace should be—gentle yet unstoppable.\"\n—Augustin IV"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/1923ffb2-1fab-475a-914a-120312e26628.jpg?1783943452"
        ruling("2006-05-01", "If this enters in a way other than announcing it as a spell, then the appropriate mana can't have been paid, and you'll have to sacrifice it.")
    }
}
