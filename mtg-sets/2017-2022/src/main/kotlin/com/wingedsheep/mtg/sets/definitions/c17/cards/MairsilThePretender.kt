package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.DonorCards
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val MairsilThePretender = card("Mairsil, the Pretender") {
    manaCost = "{1}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Human Wizard"
    power = 4
    toughness = 4
    oracleText = "When Mairsil enters, you may exile an artifact or creature card from your hand or graveyard and " +
        "put a cage counter on it.\n" +
        "Mairsil has all activated abilities of all cards you own in exile with cage counters on them. You " +
        "may activate each of those abilities only once each turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val candidates = gather(CardSource.FromMultipleZones(
                zones = listOf(Zone.HAND, Zone.GRAVEYARD),
                player = Player.You,
                filter = GameObjectFilter.Creature or GameObjectFilter.Artifact,
            ))
            val card = chooseUpTo(1, candidates, prompt = "Exile an artifact or creature card with a cage counter")
            run(Effects.Exile(card.asTarget, addCounterType = CounterType.CAGE))
        }
    }

    staticAbility {
        ability = HasAllActivatedAbilitiesOfCards(
            donors = DonorCards.ALL_EXILE,
            cardFilter = GameObjectFilter.Any.ownedByYou().withCounter(CounterType.CAGE),
            oncePerTurnEach = true,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "41"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87b71b08-668c-4b32-8243-8def1a9acf26.jpg?1783935936"
        ruling("2017-08-25", "The exiled cards remain exiled with cage counters when Mairsil leaves the battlefield. If Mairsil returns to the battlefield, it will see all of those exiled cards with cage counters on them.")
        ruling("2017-08-25", "Activated abilities contain a colon. They're generally written \"[Cost]: [Effect].\" Some keyword abilities (such as equip) are activated abilities and will have colons in their reminder text. Mairsil won't gain triggered abilities (which start with \"when,\" \"whenever,\" or \"at\").")
        ruling("2017-08-25", "If an activated ability of a card in exile with a cage counter on it references the card it's printed on by name, treat Mairsil's instance of that ability as though it referenced Mairsil by name instead. For instance, if Mairsil exiles Magus of the Mind, the cost to activate the ability includes sacrificing Mairsil, not sacrificing Magus of the Mind.")
        ruling("2017-08-25", "If Mairsil has an equip ability, activating it won't cause anything to happen. Mairsil doesn't become attached to a creature. They may remain friends.")
        ruling("2017-08-25", "If you have a creature enter the battlefield as a copy of Mairsil, its first ability triggers. You won't be able to activate any abilities before the \"legend rule\" applies, but the triggered ability will still let you exile another card with a cage counter regardless of which Mairsil you keep.")
        ruling("2017-08-25", "If Mairsil gains an activated ability that's normally linked to another activated ability of the card it came from, those two abilities Mairsil gains are linked for as long as Mairsil remains on the battlefield. For example, if Mairsil exiles Izzet Chemister, cards exiled with the first ability Mairsil gained from Izzet Chemister can be cast if you activate the second ability it gained that way. Izzet Chemister itself can't be cast this way, and if Mairsil leaves the battlefield before activating that second ability, the cards exiled with that first ability are lost forever.")
        ruling("2017-08-25", "If multiple cards exiled with cage counters on them have the same ability, Mairsil will have multiple instances of that ability. Each may be activated once each turn.")
        ruling("2017-08-25", "If another player gains control of Mairsil, it will have the abilities of only cards that player owns in exile with cage counters on them.")
        ruling("2017-08-25", "If Mairsil gains an activated ability that's normally linked to a non-activated ability of the card it came from, the ability Mairsil has isn't linked to any ability. For example, if Mairsil exiles Prototype Portal, the activated ability creates no tokens at all; it doesn't create Prototype Portal tokens.")
        ruling("2017-08-25", "If one of Mairsil's abilities doesn't resolve, most likely because its target became illegal before it resolved, it can't be activated again in the same turn.")
        ruling("2017-08-25", "If Mairsil has a crew ability, creatures can crew Mairsil. It'll become an artifact creature, but its power and toughness remain unchanged.")
    }
}
