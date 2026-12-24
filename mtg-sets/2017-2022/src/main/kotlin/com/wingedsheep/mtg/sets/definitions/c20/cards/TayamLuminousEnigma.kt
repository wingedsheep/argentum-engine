package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination

val TayamLuminousEnigma = card("Tayam, Luminous Enigma") {
    manaCost = "{1}{W}{B}{G}"
    colorIdentity = "WBG"
    typeLine = "Legendary Creature — Nightmare Beast"
    power = 3
    toughness = 3
    oracleText = "Each other creature you control enters with an additional vigilance counter on it.\n" +
        "{3}, Remove three counters from among creatures you control: Mill three cards, then return a " +
        "permanent card with mana value 3 or less from your graveyard to the battlefield."

    replacementEffect(EntersWithCounters(counterType = CounterType.VIGILANCE, count = 1, otherOnly = true))

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{3}"),
            Costs.RemoveCounters(count = 3, counterType = null, filter = GameObjectFilter.Creature),
        )
        effect = Effects.Pipeline {
            mill(3)
            val legal = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Permanent.manaValueAtMost(3))
            val selected = chooseExactly(1, legal, prompt = "Return a permanent card to the battlefield")
            move(selected, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "16"
        artist = "Sam Burley"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05b837a2-5773-4340-87f9-b4d6a43deb27.jpg?1783931228"
        ruling("2020-04-17", "You can remove any three counters to activate Tayam’s last ability, not just vigilance counters.")
        ruling("2020-04-17", "If a card in your graveyard has {X} in its mana cost, X is considered to be 0.")
        ruling("2020-04-17", "Because the activated ability doesn’t target the permanent card in your graveyard, you may choose one of the three cards you put there from your library.")
    }
}
