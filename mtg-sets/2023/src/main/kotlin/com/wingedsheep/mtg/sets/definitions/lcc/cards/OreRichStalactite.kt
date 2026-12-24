package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.craft
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.ManaRestriction

private val OreRichStalactiteFront = card("Ore-Rich Stalactite") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "{T}: Add {R}. Spend this mana only to cast an instant or sorcery spell.\n" +
        "Craft with four or more red instant and/or sorcery cards {3}{R}{R} ({3}{R}{R}, Exile this " +
        "artifact, Exile the four or more from your graveyard: Return this card transformed under its " +
        "owner's control. Craft only as a sorcery.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED, restriction = ManaRestriction.InstantOrSorceryOnly)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    craft(
        filter = GameObjectFilter.InstantOrSorcery.withColor(Color.RED),
        cost = "{3}{R}{R}",
        minCount = 4,
        materialDescription = "four or more red instant and/or sorcery cards"
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Tomek Larek"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5f2f5e5-e408-4db1-87c3-b667f21ad509.jpg?1783913938"
        ruling("2023-11-10", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
        ruling("2023-11-10", "You choose whether or not to cast the exiled card as Cosmium Catalyst's activated ability resolves. If you do, you do so as part of the resolution of that ability. You can't wait to cast it later in the turn. Timing restrictions based on the card's type are ignored.")
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, those must be paid to cast the card.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
    }
}

private val OreRichStalactiteBack = card("Cosmium Catalyst") {
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "{1}{R}, {T}: Choose an exiled card used to craft this artifact at random. You may cast that card " +
        "without paying its mana cost."

    colorIndicator = "R"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        effect = Effects.Pipeline {
            val materials = gather(CardSource.CraftedMaterials)
            val card = chooseRandom(1, from = materials)
            castOneForFree(card)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Tomek Larek"
        flavorText = "Deep goblins laugh at humans' wands. They cast spells with their hammers."
        imageUri = "https://cards.scryfall.io/normal/back/c/5/c5f2f5e5-e408-4db1-87c3-b667f21ad509.jpg?1783913938"
        ruling("2023-11-10", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
        ruling("2023-11-10", "You choose whether or not to cast the exiled card as Cosmium Catalyst's activated ability resolves. If you do, you do so as part of the resolution of that ability. You can't wait to cast it later in the turn. Timing restrictions based on the card's type are ignored.")
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, those must be paid to cast the card.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
    }
}

val OreRichStalactite: CardDefinition = CardDefinition.doubleFacedPermanent(
    frontFace = OreRichStalactiteFront,
    backFace = OreRichStalactiteBack
)
