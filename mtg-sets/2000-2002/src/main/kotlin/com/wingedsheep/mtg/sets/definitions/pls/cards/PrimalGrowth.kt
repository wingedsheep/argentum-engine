package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val PrimalGrowth = card("Primal Growth") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Kicker—Sacrifice a creature. (You may sacrifice a creature in addition to any other costs as you " +
        "cast this spell.)\n" +
        "Search your library for a basic land card, put that card onto the battlefield, then shuffle. If " +
        "this spell was kicked, instead search your library for up to two basic land cards, put them onto " +
        "the battlefield, then shuffle."

    keywordAbility(KeywordAbility.kicker(Costs.additional.SacrificePermanent(filter = GameObjectFilter.Creature)))

    spell {
        effect = Effects.If(
            Conditions.WasKicked,
            Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, count = 2, destination = SearchDestination.BATTLEFIELD, entersTapped = false),
            Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, count = 1, destination = SearchDestination.BATTLEFIELD, entersTapped = false)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d4a3c83-faaa-4dd9-9349-abcaf09cc7a8.jpg?1783945611"
        ruling("2004-10-04", "You may choose not to find any basic lands when you search.")
        ruling("2004-10-04", "Because the \"search\" requires you to find a card with certain characteristics, you don't have to find the card if you don't want to.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
    }
}
