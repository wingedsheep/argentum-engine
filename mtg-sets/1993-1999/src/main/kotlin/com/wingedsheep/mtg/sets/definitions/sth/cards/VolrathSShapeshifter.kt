package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val VolrathSShapeshifter = card("Volrath's Shapeshifter") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Shapeshifter"
    power = 0
    toughness = 1
    oracleText = "As long as the top card of your graveyard is a creature card, this creature has the full text of " +
        "that card and has the text \"{2}: Discard a card.\" (This creature has that card's name, mana cost, " +
        "color, types, abilities, power, and toughness.)\n" +
        "{2}: Discard a card."

    flags(AbilityFlag.FULL_TEXT_OF_TOP_CREATURE)

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Patterns.Hand.discardCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec89ee13-34ef-41c8-8fe4-0a6b21df2032.jpg?1783946565"
        ruling("2008-08-01", "The ability that sets its characteristics is a text-changing effect.")
        ruling("2004-10-04", "If the top card in the graveyard has any other undefined characteristics, then those characteristics are not acquired and the shapeshifter uses the characteristic from its own card.")
        ruling("2004-10-04", "If the top card in your graveyard is a creature card, this card uses the listed characteristics, including color and any other types. But, this card keeps the granted ability in addition to those from the card being copied.")
        ruling("2004-10-04", "When it changes forms, any \"enters\" abilities of the card it \"copies\" do not trigger.")
        ruling("2004-10-04", "A copy of a Volrath's Shapeshifter will have the shapeshifting ability.")
        ruling("2004-10-04", "If the top card in your graveyard isn't a creature card (meaning a card with the type Creature, which may or may not have other types such as Artifact or Enchantment), then it's just a 0/1 blue creature. Older cards of type Summon are also Creature cards.")
    }
}
