package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FiligreeRacer = card("Filigree Racer") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Artifact — Vehicle"
    power = 5
    toughness = 5
    oracleText = "When this Vehicle enters, you get {E}{E}{E}{E} (four energy counters).\n" +
        "Whenever this Vehicle attacks, you may pay {E}{E}. When you do, target instant or sorcery card in " +
        "your graveyard gains jump-start until end of turn. (You may cast that card from your graveyard by " +
        "discarding a card in addition to paying its other costs. Then exile it.)\n" +
        "Crew 1"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GetEnergy(4)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ReflexiveTrigger(action = Effects.PayExactCounters(CounterType.ENERGY, 2)) {
            val card = target(TargetFilter.InstantOrSorceryInYourGraveyard)
            effect = Effects.GrantFlashback(card, additionalCost = Costs.additional.DiscardCards(1))
        }
    }

    keywordAbility(KeywordAbility.crew(1))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Gaboleps"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a00c289a-646c-4b4c-b028-fa7783adc8f3.jpg?1783911422"
        ruling("2024-06-07", "If an effect allows you to pay an alternative cost rather than a spell's mana cost, you may pay that alternative cost when you jump-start a spell. You'll still discard a card as an additional cost to cast it.")
        ruling("2024-06-07", "When casting a spell with jump-start, you must still follow any timing restrictions and permissions, including those based on the card's type. For instance, you can cast a sorcery using jump-start only when you could normally cast a sorcery.")
        ruling("2024-06-07", "A spell cast using jump-start will always be exiled afterward, whether it resolves, it's countered, or it leaves the stack in some other way.")
    }
}
