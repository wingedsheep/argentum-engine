package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TigerSharkAbyssalHunter = card("Tiger Shark, Abyssal Hunter") {
    manaCost = "{2}{U/B}{U/B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Shark Human Villain"
    power = 2
    toughness = 3
    oracleText = "Whenever Tiger Shark enters or attacks, he connives. (Draw a card, then discard a card. If you " +
        "discarded a nonland card, put a +1/+1 counter on this creature.)\n" +
        "{4}{U/B}: Tiger Shark can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.Connive()
    }

    activatedAbility {
        cost = Costs.Mana("{4}{U/B}")
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "747"
        artist = "April Prime"
        flavorText = "\"The sea shall acknowledge a new master . . . a new tyranny!\""
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a7b5a4c-b801-446a-984f-42349b7f8bfe.jpg?1783903030"
    }
}
