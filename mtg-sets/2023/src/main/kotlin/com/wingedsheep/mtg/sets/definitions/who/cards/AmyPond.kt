package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.events.Recipient

val AmyPond = card("Amy Pond") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human"
    power = 2
    toughness = 2
    oracleText = "Partner with Rory Williams (When this creature enters, target player may put Rory into their hand " +
        "from their library, then shuffle.)\n" +
        "Whenever Amy Pond deals combat damage to a player, choose a suspended card you own and remove " +
        "that many time counters from it.\n" +
        "Doctor's companion (You can have two commanders if the other is the Doctor.)"

    keywordAbility(KeywordAbility.partnerWith("Rory Williams"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(player.asPlayer, Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Rory Williams"), count = 1,
            destination = SearchDestination.HAND, reveal = true, shuffleAfter = true
        )))
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val chosen = chooseExactly(1, gather(Zone.EXILE, filter = GameObjectFilter.Any.suspended()))
            ifNotEmpty(chosen) { run(Effects.RemoveCounters(CounterType.TIME, DynamicAmounts.triggerDamageAmount(), chosen.asTarget)) }
        }
    }

    keywordAbility(KeywordAbility.doctorsCompanion())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e50a2faa-91e3-4e89-ba8d-2cbf7ac005c0.jpg?1783914655"
        ruling("2023-10-13", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle.\"")
        ruling("2023-10-13", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2023-10-13", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2023-10-13", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2023-10-13", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2023-10-13", "Amy Pond has two different partner abilities, but you can't have Amy, Rory, and the Doctor as your commanders at the same time. Amy must choose one of the two. Even if your other commander is one of the Doctor cards, however, the \"Partner with Rory Williams\" ability can still search for Rory in a library.")
        ruling("2023-10-13", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2023-10-13", "A suspended card is a card that (1) has suspend, (2) is in exile, and (3) has one or more time counters on it.")
        ruling("2023-10-13", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined.")
        ruling("2023-10-13", "Although Doctor's companion is a new variant of the partner ability, the rules for partner have not otherwise changed. Notably, Time Lord Doctors and cards with Doctor's companion do not interact with cards which have another partner ability.")
        ruling("2023-10-13", "The Doctor's companion ability allows you to have two commanders if one has the ability and the other is a legendary creature that is a Time Lord Doctor and has no other creature types. Creatures with the changeling ability, for example, can't be a second commander this way.")
        ruling("2023-10-13", "If you remove the last time counter from a suspended card this way, you will cast that card.")
        ruling("2023-10-13", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander.")
    }
}
