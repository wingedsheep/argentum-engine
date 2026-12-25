package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DonaldBlakeGuiseOfThor = card("Donald Blake, Guise of Thor") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Doctor"
    power = 1
    toughness = 3
    oracleText = "Lifelink\n" +
        "Power-up — {4}{W}{W}: Put two +1/+1 counters and a flying counter on Donald Blake. He becomes a " +
        "God Warrior Hero. (He loses all other creature types. Activate each power-up ability only once. " +
        "Reduce the cost by his mana cost if he entered this turn.)"

    keywords(Keyword.LIFELINK)

    activatedAbility {
        cost = Costs.Mana("{4}{W}{W}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self) then
            Effects.AddCounters(CounterType.FLYING, 1, EffectTarget.Self) then
            Effects.SetCreatureSubtypes(setOf("God", "Warrior", "Hero"))
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "592"
        artist = "Jurijus Chitrovas"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad0c9940-49fe-410e-b1bd-614b991c2e43.jpg?1783903085"
    }
}
