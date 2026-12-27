package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity

val NovijenSages = card("Novijen Sages") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Advisor Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 4 (This creature enters with four +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "{1}, Remove two +1/+1 counters from among creatures you control: Draw a card."

    graft(4)

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.RemoveCounters(2, CounterType.PLUS_ONE_PLUS_ONE, Filters.Creature)
        )
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04ec467e-5d4a-4941-ac30-801ed681da54.jpg?1783943438"
        ruling("2006-05-01", "To activate the activated ability, either remove two +1/+1 counters from a single creature you control or remove one +1/+1 counter from each of two different creatures you control.")
    }
}
