package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.craft
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

private val TetzinGnomeChampionFront = card("Tetzin, Gnome Champion") {
    manaCost = "{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Artifact Creature — Gnome"
    power = 2
    toughness = 2
    oracleText = "Whenever Tetzin or another double-faced artifact you control enters, mill three cards. You may " +
        "put an artifact card from among them into your hand.\n" +
        "Craft with six artifacts {4} ({4}, Exile this artifact, Exile the six from among other permanents " +
        "you control and/or cards from your graveyard: Return this card transformed under its owner's " +
        "control. Craft only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.youControl().withCardPredicate(CardPredicate.IsDoubleFaced)).enters()
        effect = Effects.Pipeline {
            val milled = mill(3)
            val artifact = chooseUpTo(
                1, from = milled, filter = GameObjectFilter.Artifact, showAllCards = true,
                prompt = "You may put an artifact card into your hand",
                selectedLabel = "Put in hand", remainderLabel = "Leave in graveyard"
            )
            toHand(artifact)
        }
    }

    craft(GameObjectFilter.Artifact, "{4}", count = 6)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/0502deea-95ad-4b6d-a3ac-d3adcd607624.jpg?1783913937"
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
        ruling("2023-11-10", "You can target any double-faced artifact you control with The Golden-Gear Colossus's triggered ability. Due to a 2025 rules change, all double-faced cards and transforming tokens can transform.")
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
    }
}

private val TetzinGnomeChampionBack = card("The Golden-Gear Colossus") {
    colorIdentity = "WUR"
    typeLine = "Legendary Artifact Creature — Gnome"
    power = 6
    toughness = 6
    oracleText = "Vigilance, trample\n" +
        "Whenever The Golden-Gear Colossus enters or attacks, transform up to one other target " +
        "double-faced artifact you control. Create two 1/1 colorless Gnome artifact creature tokens."

    colorIndicator = "WUR"

    keywords(Keyword.VIGILANCE, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        val t = target(TargetFilter(GameObjectFilter.Artifact.youControl().withCardPredicate(CardPredicate.IsDoubleFaced)).other(), optional = true)
        effect = Effects.Transform(t) then Effects.CreateToken(
            power = 1, toughness = 1, count = 2,
            creatureTypes = setOf("Gnome"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/6/d/6def709a-53b3-4520-9544-74ab6472d256.jpg?1783913604"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Kekai Kotaki"
        flavorText = "The sum is greater than the parts."
        imageUri = "https://cards.scryfall.io/normal/back/0/5/0502deea-95ad-4b6d-a3ac-d3adcd607624.jpg?1783913937"
        ruling("2023-11-10", "You may exile tokens you control as part of the materials required. However, because they aren't cards and won't stay in exile, any abilities that refer to what you \"used to craft\" the back faces won't refer to anything.")
        ruling("2023-11-10", "You can target any double-faced artifact you control with The Golden-Gear Colossus's triggered ability. Due to a 2025 rules change, all double-faced cards and transforming tokens can transform.")
        ruling("2023-11-10", "If the materials required include multiple objects, you may exile some of them from among permanents you control and the rest from among cards in your graveyard. You don't have to choose all permanents or all cards from your graveyard.")
        ruling("2023-11-10", "If a card that isn't a double-faced card becomes a copy of a card with craft, it'll stay in exile if you activate the craft ability. It won't return to the battlefield.")
        ruling("2023-11-10", "The back faces of some cards with craft refer to cards \"used to craft\" it. This refers to the cards exiled as part of the cost of the craft ability of the front face. Those cards are considered to be \"used to craft\" that permanent as long as they remain exiled and the permanent remains on the battlefield, even if the permanent's controller changes or some of its characteristics change (because of a copy effect, for example.)")
    }
}

val TetzinGnomeChampion: CardDefinition = CardDefinition.doubleFacedPermanent(
    frontFace = TetzinGnomeChampionFront,
    backFace = TetzinGnomeChampionBack
)
