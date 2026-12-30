package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AtreusImpulsiveSon = card("Atreus, Impulsive Son") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — God Archer"
    power = 2
    toughness = 4
    oracleText = "Reach\n" +
        "{3}, {T}: Draw a card for each experience counter you have, then discard a card. Atreus deals 2 damage to each opponent.\n" +
        "Partner—Father & son (You can have two commanders if both have this ability.)"

    keywords(Keyword.REACH)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.DrawCards(DynamicAmounts.playerCounterCount(CounterType.EXPERIENCE)) then
            Effects.Discard(1) then
            Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    keywordAbility(KeywordAbility.partnerNamed("Father & son"))

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2212"
        artist = "Nathaniel Himawan"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e53b0b2-dba1-4a95-80c4-622ab1a547a4.jpg?1783905131"
    }
}
