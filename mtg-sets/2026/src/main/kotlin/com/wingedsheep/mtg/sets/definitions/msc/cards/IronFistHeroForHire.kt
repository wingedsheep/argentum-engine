package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IronFistHeroForHire = card("Iron Fist, Hero for Hire") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Mercenary Hero"
    power = 2
    toughness = 2
    oracleText = "Trample\n" +
        "Prowess (Whenever you cast a noncreature spell, this creature gets +1/+1 until end of turn.)\n" +
        "Power-up — {7}{R}: Iron Fist deals 5 damage divided as you choose among up to five targets. Put " +
        "five +1/+1 counters on Iron Fist. (Activate each power-up ability only once. Reduce the cost by " +
        "his mana cost if he entered this turn.)"

    keywords(Keyword.TRAMPLE)

    prowess()

    activatedAbility {
        isPowerUp = true
        cost = Costs.Mana("{7}{R}")
        target = AnyTarget(count = 5, minCount = 0, optional = true)
        effect = Effects.DividedDamage(total = 5, minTargets = 0, maxTargets = 5) then
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 5, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "692"
        artist = "Mateus Manhanini"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f1cdf84-c034-4435-8ce7-50f6b777fb57.jpg?1783903049"
    }
}
