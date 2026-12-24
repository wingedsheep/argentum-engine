package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EntryCounter

val ChiefMontgomeryScott = card("Chief Montgomery Scott") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Human Artificer"
    power = 3
    toughness = 3
    oracleText = "Strange new worlds — {6}, {T}: You may put a creature or Spacecraft card from your hand onto the " +
        "battlefield. It enters with X additional +1/+1 counters on it if it's a creature and X additional " +
        "charge counters on it if it's a Spacecraft, where X is the number of differently named lands you " +
        "control."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{6}"), Costs.Tap)
        effect = Effects.Pipeline {
            val candidates = gather(Zone.HAND, filter = GameObjectFilter.Creature or GameObjectFilter.Any.withSubtype("Spacecraft"))
            val card = chooseUpTo(1, candidates)
            ifNotEmpty(card) {
                val lands = DynamicAmounts.differentlyNamedLandsYouControl()
                run(Effects.Move(
                    card.asTarget, Zone.BATTLEFIELD, fromZone = Zone.HAND,
                    entryCounters = listOf(
                        EntryCounter(CounterType.PLUS_ONE_PLUS_ONE, onlyIf = GameObjectFilter.Creature, count = lands),
                        EntryCounter(CounterType.CHARGE, onlyIf = GameObjectFilter.Any.withSubtype("Spacecraft"), count = lands)
                    )
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "88"
        artist = "Mark Spears"
        flavorText = "\"I'm giving her all she's got, Captain!\""
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9e26096a-88a1-4086-9fa7-7be932b2885c.jpg?1793281250"
        ruling("2026-10-07", "To determine the number of differently named lands you control, count each land you control once, but only if its English name isn't exactly the same as another land you've already counted this way.")
    }
}
