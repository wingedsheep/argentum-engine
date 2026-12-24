package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.training
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val JennyFlint = card("Jenny Flint") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Detective"
    power = 2
    toughness = 2
    oracleText = "Partner with Madame Vastra\n" +
        "First strike\n" +
        "Training (Whenever this creature attacks with another creature with greater power, put a +1/+1 " +
        "counter on this creature.)\n" +
        "Whenever you sacrifice a Clue or Food, put a +1/+1 counter on another target creature you control."

    keywordAbility(KeywordAbility.partnerWith("Madame Vastra"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Effects.ForEachPlayer(player.asPlayer, Effects.May(Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.named("Madame Vastra"), count = 1,
            destination = SearchDestination.HAND, reveal = true, shuffleAfter = true
        )))
    }

    keywords(Keyword.FIRST_STRIKE)
    training()

    triggeredAbility {
        trigger = Triggers.you.sacrifices(GameObjectFilter.Any.withAnySubtype("Clue", "Food"))
        val t = target(TargetFilter.CreatureYouControl.other())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "136"
        artist = "Syd Mills"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74ebd099-ce57-4053-8f25-d18b3d47fac4.jpg?1783914632"
        ruling("2023-10-13", "The second ability represented by the \"partner with [name]\" keyword modifies the rules for deck construction in the Commander variant and has no function outside of that variant. If a legendary creature card with \"partner with [name]\" is designated as your commander, the named legendary creature card can also be designated as your commander.")
        ruling("2023-10-13", "Once a creature's training ability has triggered, destroying the other attacking creature or reducing its power won't stop the creature with training from getting a +1/+1 counter.")
        ruling("2023-10-13", "\"Partner with [name]\" represents two abilities. The first is a triggered ability: \"When this permanent enters the battlefield, target player may search their library for a card named [name], reveal it, put it into their hand, then shuffle.\"")
        ruling("2023-10-13", "A creature's training ability triggers only when both that creature and a creature with greater power are declared as attackers. Increasing a creature's power after attackers are declared won't cause a training ability to trigger.")
        ruling("2023-10-13", "Note that the target player searches their library (which may be affected by effects such as that of Stranglehold) and that the card they find is revealed, even though these words aren't included in the ability's reminder text.")
    }
}
