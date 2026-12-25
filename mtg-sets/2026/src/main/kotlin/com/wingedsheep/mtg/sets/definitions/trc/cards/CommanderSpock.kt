package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ZonePlacement

val CommanderSpock = card("Commander Spock") {
    manaCost = "{2}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Vulcan Human Scientist"
    power = 3
    toughness = 5
    oracleText = "Strange new worlds — Whenever Commander Spock enters or attacks, reveal the top card of your " +
        "library. You may cast that card without paying its mana cost if that spell's mana value is equal " +
        "to or less than the number of differently named lands you control. If it's a land card, you may " +
        "put it onto the battlefield tapped. If that card is still on top of your library, draw a card."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1), revealed = true)
            ifNotEmpty(top, filter = GameObjectFilter.Land) {
                val land = chooseUpTo(1, top)
                move(land, CardDestination.ToZone(Zone.BATTLEFIELD, placement = ZonePlacement.Tapped))
                ifNotEmpty(exclude(top, land)) { run(Effects.DrawCards(1)) }
            } orElse {
                val chosen = chooseSpell(top, filter = GameObjectFilter.Any.manaValueAtMostDynamic(DynamicAmounts.differentlyNamedLandsYouControl()))
                val cast = runStoringCollection { key -> Effects.CastFromCollectionWithoutPayingCost(chosen, storeCastTo = key) }
                ifNotEmpty(exclude(top, cast)) { run(Effects.DrawCards(1)) }
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Sam Kennedy"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf114392-a38d-4117-aa41-911d6dc1051b.jpg?1792551005"
        ruling("2026-10-07", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2026-10-07", "If you cast a spell \"without paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker. If the spell has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2026-10-07", "You cast the card while Commander Spock's ability is resolving and still on the stack. You can't wait to play it later in the turn. Timing restrictions based on its types are ignored.")
        ruling("2026-10-07", "If the revealed card has {X} in its mana cost, X is 0 for the purpose of determining its mana value.")
        ruling("2026-10-07", "To determine the number of differently named lands you control, count each land you control once, but only if its English name isn't exactly the same as another land you've already counted this way.")
    }
}
