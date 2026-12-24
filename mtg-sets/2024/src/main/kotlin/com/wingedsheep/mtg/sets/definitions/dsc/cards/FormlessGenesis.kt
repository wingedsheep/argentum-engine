package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.references.Player

val FormlessGenesis = card("Formless Genesis") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Kindred Sorcery — Shapeshifter"
    oracleText = "Changeling (This card is every creature type.)\n" +
        "Create an X/X colorless Shapeshifter creature token with changeling and deathtouch, where X is " +
        "the number of land cards in your graveyard.\n" +
        "Retrace (You may cast this card from your graveyard by discarding a land card in addition to " +
        "paying its other costs.)"

    keywords(Keyword.CHANGELING)

    spell {
        val lands = DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Land)
        effect = Effects.CreateToken(
            power = 0, toughness = 0, count = 1,
            creatureTypes = setOf("Shapeshifter"),
            keywords = setOf(Keyword.CHANGELING, Keyword.DEATHTOUCH),
            dynamicPower = lands, dynamicToughness = lands,
            imageUri = "https://cards.scryfall.io/normal/front/b/f/bf1aef3b-3b2b-4947-ba34-dc2fc616f7e0.jpg?1783909278"
        )
    }

    staticAbility {
        ability = MayCastSelfFromZones(
            zones = listOf(Zone.GRAVEYARD),
            additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b8f0323-8027-49cb-962e-a06badb1c41b.jpg?1783909654"
        ruling("2024-09-20", "A retrace card cast from your graveyard follows the normal timing rules for its card type.")
        ruling("2024-09-20", "The subtype Shapeshifter that appears on the type line is mostly there to reinforce the flavor. A spell or token with changeling is just as much an Elf, a Dwarf, a Sliver, a Goat, a Coward, and a Zombie as it is a Shapeshifter.")
        ruling("2024-09-20", "The value of X is determined only once, as Formless Genesis resolves. The token's power and toughness won't change if the number of land cards in your graveyard later changes.")
        ruling("2024-09-20", "When a retrace spell you cast from your graveyard resolves, fails to resolve, or is countered, it's put back into your graveyard. You may use the retrace ability to cast it again.")
        ruling("2024-09-20", "Changeling is a characteristic-defining ability. It functions in all zones.")
        ruling("2024-09-20", "If the active player casts a spell that has retrace, that player may cast that card again after it resolves, before another player can remove the card from the graveyard. The active player has priority after the spell resolves, so they can immediately cast a new spell. Since casting a card with retrace from the graveyard moves that card onto the stack, no one else would have the chance to affect it while it's still in the graveyard.")
        ruling("2024-09-20", "Casting a card by using its retrace ability works just like casting any other spell, with two exceptions: You're casting it from your graveyard rather than your hand, and you must discard a land card in addition to any other costs.")
    }
}
