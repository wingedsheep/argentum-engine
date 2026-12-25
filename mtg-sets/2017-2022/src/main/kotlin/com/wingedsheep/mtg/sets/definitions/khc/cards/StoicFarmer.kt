package com.wingedsheep.mtg.sets.definitions.khc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val StoicFarmer = card("Stoic Farmer") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Dwarf Peasant"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, search your library for a basic Plains card and reveal it. If an " +
        "opponent controls more lands than you, put it onto the battlefield tapped. Otherwise, put it into " +
        "your hand. Then shuffle.\n" +
        "Foretell {1}{W} (During your turn, you may pay {2} and exile this card from your hand face down. " +
        "Cast it on a later turn for its foretell cost.)"

    keywordAbility(KeywordAbility.foretell("{1}{W}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val plains = GameObjectFilter.BasicLand.withSubtype(Subtype.PLAINS)
        effect = Effects.If(
            condition = Conditions.OpponentControlsMoreLands,
            then = Patterns.Library.searchLibrary(
                filter = plains, destination = SearchDestination.BATTLEFIELD,
                entersTapped = true, reveal = true,
            ),
            otherwise = Patterns.Library.searchLibrary(filter = plains, reveal = true),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "5"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f53f39e9-f07e-444f-8420-4545e56253e5.jpg?1783928340"
        ruling("2021-02-05", "If you’re casting a foretold card from exile for its foretell cost, you can’t choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2021-02-05", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player’s turn. In most cases, if you foretell a card that isn’t an instant (or doesn’t have flash), you’ll have to wait until your next turn to cast it.")
        ruling("2021-02-05", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you’re taking the action, no other player can respond by trying to remove the card from your hand.")
    }
}
