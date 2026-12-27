package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantForetellToCardsInHand

val SingingTowersOfDarillium = card("Singing Towers of Darillium") {
    colorIdentity = ""
    typeLine = "Plane — Darillium"
    oracleText = "Each nonland card in your hand without foretell has foretell. Its foretell cost is equal to its mana cost reduced by {2}. (During your turn, you may pay {2} and exile it from your hand face down. Cast it on a later turn for its foretell cost.)\nWhenever chaos ensues, you may cast a foretold card you own from exile without paying its mana cost this turn."

    staticAbility {
        ability = GrantForetellToCardsInHand(GameObjectFilter.Nonland, costReduction = 2)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.Pipeline {
            val foretold = GameObjectFilter.Any.ownedByYou().foretold()
            run(Effects.GrantMayPlayFromExile(
                gather(Zone.EXILE, filter = foretold),
                includeMatchingExiledCards = foretold,
                nonLandOnly = true, maxPlays = 1, withoutPayingManaCost = true,
            ))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "598"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b30f88bd-426a-48fb-a921-c7c5831120bd.jpg?1783914451"
        ruling("2023-10-13", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player's turn. In most cases, if you foretell a card that isn't an instant (or doesn't have flash), you'll have to wait until your next turn to cast it.")
        ruling("2023-10-13", "If you're casting a foretold card from exile for its foretell cost, you can't choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2023-10-13", "The reduction of the foretell cost applies only to generic mana in the foretell cost. It can't reduce requirements of specific colors of mana. For example, if you foretell a card in your hand with mana cost {1}{G}{G}, its foretell cost will be {G}{G}.")
        ruling("2023-10-13", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you're taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2023-10-13", "Cards that are foretold by virtue of Singing Towers of Darillium's ability won't continue to have the foretell ability once they leave your hand, but you can still cast them from exile on a later turn for the foretell costs they were given by Singing Towers of Darillium.")
    }
}
