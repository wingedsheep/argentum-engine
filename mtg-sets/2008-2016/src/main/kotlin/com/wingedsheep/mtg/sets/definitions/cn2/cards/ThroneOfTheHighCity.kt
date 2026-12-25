package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val ThroneOfTheHighCity = card("Throne of the High City") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "{T}: Add {C}.\n" +
        "{4}, {T}, Sacrifice this land: You become the monarch."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.BecomeMonarch()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "Titus Lunter"
        flavorText = "A shining symbol of Paliano's true ruler—ambition."
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22766d81-21ca-429a-b2e2-fdb338a33aa4.jpg?1783937338"
        ruling("2016-08-23", "Abilities that trigger whenever you \"become the monarch\" trigger only if you aren't already the monarch. For example, if you are already the monarch as Custodi Lich enters the battlefield, its last ability won't trigger.")
        ruling("2016-08-23", "Being the monarch carries two inherent triggered abilities. \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2016-08-23", "If the triggered ability that causes the monarch to draw a card goes on the stack, and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2016-08-23", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward.")
    }
}
