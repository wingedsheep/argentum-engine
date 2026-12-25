package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.craft
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.TimingRule

private val EyeOfOjerTaqFront = card("Eye of Ojer Taq") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "Craft with two that share a card type {6} ({6}, Exile this artifact, Exile the two from among " +
        "other permanents you control and/or cards from your graveyard: Return this card transformed under " +
        "its owner's control. Craft only as a sorcery.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    craft(
        filter = GameObjectFilter.Any,
        cost = "{6}",
        minCount = 2, maxCount = 2,
        sharedCardType = true,
        materialDescription = "two that share a card type"
    )

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "15"
        artist = "Erikas Perl"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15304957-dbb5-4010-a0a6-27343d4c20a3.jpg?1783913936"
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "Card types that may appear in a normal game of Magic are artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Supertypes such as snow and basic may not be chosen. Subtypes such as Bird, Equipment, and Forest also may not be chosen. Land may be chosen, but it's not a good idea.")
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
    }
}

private val EyeOfOjerTaqBack = card("Apex Observatory") {
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped. As it enters, choose a card type shared among two exiled cards used " +
        "to craft it.\n" +
        "{T}: The next spell you cast this turn of the chosen type can be cast without paying its mana cost."

    replacementEffect(EntersTapped())

    replacementEffect(
        OnEnterRun(Effects.ChooseCardTypeForSource(
            sharedByCraftMaterials = true,
            prompt = "Choose a card type shared by two cards used to craft this artifact"
        ))
    )

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.GrantNextSpellFreeCast(GameObjectFilter.Any.ofChosenCardTypeComponent())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "15"
        artist = "Erikas Perl"
        flavorText = "Though they had never left the Core, the Oltec knew the stars."
        imageUri = "https://cards.scryfall.io/normal/back/1/5/15304957-dbb5-4010-a0a6-27343d4c20a3.jpg?1783913936"
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "Card types that may appear in a normal game of Magic are artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Supertypes such as snow and basic may not be chosen. Subtypes such as Bird, Equipment, and Forest also may not be chosen. Land may be chosen, but it's not a good idea.")
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
    }
}

val EyeOfOjerTaq: CardDefinition = CardDefinition.doubleFacedPermanent(
    frontFace = EyeOfOjerTaqFront,
    backFace = EyeOfOjerTaqBack
)
