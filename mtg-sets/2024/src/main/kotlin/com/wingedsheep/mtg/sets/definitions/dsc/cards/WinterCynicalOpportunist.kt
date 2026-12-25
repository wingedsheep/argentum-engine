package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.SelectionRestriction

val WinterCynicalOpportunist = card("Winter, Cynical Opportunist") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Human Warlock"
    power = 2
    toughness = 5
    oracleText = "Deathtouch\n" +
        "Whenever Winter attacks, mill three cards.\n" +
        "Delirium — At the beginning of your end step, you may exile any number of cards from your " +
        "graveyard with four or more card types among them. If you do, put a permanent card from among " +
        "them onto the battlefield with a finality counter on it."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Patterns.Library.mill(3)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val chosen = chooseAnyNumber(
                gather(Zone.GRAVEYARD),
                prompt = "Exile cards with four or more card types among them, or choose none",
                restrictions = listOf(SelectionRestriction.DistinctCardTypesAtLeast(4))
            )
            val exiled = moveTracked(chosen, CardDestination.ToZone(Zone.EXILE))
            val permanent = chooseExactly(
                1, filter(exiled, GameObjectFilter.Permanent),
                prompt = "Choose a permanent card to return with a finality counter"
            )
            move(permanent, CardDestination.ToZone(Zone.BATTLEFIELD), addCounterType = CounterType.FINALITY)
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "7"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94dc35e4-a492-4019-afcd-cbef6f59a512.jpg?1783909662"
        ruling("2024-09-20", "Multiple finality counters on a single permanent are redundant.")
        ruling("2024-09-20", "Finality counters aren't keyword counters, and a finality counter doesn't give any abilities to the permanent it's on. If that permanent loses its abilities and then would go to a graveyard, it will still be exiled instead.")
        ruling("2024-09-20", "If a permanent with a finality counter on it would be put into a graveyard from the battlefield, exile it instead.")
        ruling("2024-09-20", "Finality counters don't stop permanents from going to zones other than the graveyard from the battlefield. For example, if a permanent with a finality counter on it would be put into its owner's hand from the battlefield, it does so normally.")
    }
}
