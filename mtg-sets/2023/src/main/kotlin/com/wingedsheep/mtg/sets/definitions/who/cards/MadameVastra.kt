package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val MadameVastra = card("Madame Vastra") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Legendary Creature — Lizard Detective"
    power = 3
    toughness = 3
    oracleText = "Partner with Jenny Flint (When this creature enters, target player may put Jenny Flint into their " +
        "hand from their library, then shuffle.)\n" +
        "Madame Vastra must be blocked if able.\n" +
        "Whenever a creature dealt damage by Madame Vastra this turn dies, create a Clue token and a Food " +
        "token."

    keywordAbility(KeywordAbility.partnerWith("Jenny Flint"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(player.asPlayer, Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Jenny Flint"), count = 1,
            destination = SearchDestination.HAND, reveal = true, shuffleAfter = true
        )))
    }

    staticAbility {
        ability = MustBeBlocked()
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.wasDealtDamageBySourceThisTurn()).dies()
        effect = Effects.Investigate() then Effects.CreateFood()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "142"
        artist = "Syd Mills"
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94849571-928a-4c6d-9868-58f606941679.jpg?1783914628"
        ruling("2023-10-13", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
        ruling("2023-10-13", "If Madame Vastra is blocking or being blocked by another creature and both of those creatures are dealt lethal combat damage at the same time, they each die at the same time and the last ability will trigger.")
        ruling("2023-10-13", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle.\"")
        ruling("2023-10-13", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
    }
}
