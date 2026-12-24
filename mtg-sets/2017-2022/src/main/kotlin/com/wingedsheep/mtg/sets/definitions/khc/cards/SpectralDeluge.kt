package com.wingedsheep.mtg.sets.definitions.khc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val SpectralDeluge = card("Spectral Deluge") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return each creature your opponents control with toughness X or less to its owner's hand, where X " +
        "is the number of Islands you control.\n" +
        "Foretell {1}{U}{U} (During your turn, you may pay {2} and exile this card from your hand face " +
        "down. Cast it on a later turn for its foretell cost.)"

    keywordAbility(KeywordAbility.foretell("{1}{U}{U}"))

    spell {
        val islands = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype(Subtype.ISLAND)).count()
        val small = GameObjectFilter.Creature.opponentControls().compareNumericProperty(
            CardNumericProperty.TOUGHNESS, ComparisonOperator.LTE, islands,
        )
        effect = Effects.ForEachInGroup(GroupFilter(small), Effects.ReturnToHand(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/7238c46e-6338-4aca-96f2-934c44c8cc36.jpg?1783928340"
        ruling("2021-02-05", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you’re taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2021-02-05", "If you’re casting a foretold card from exile for its foretell cost, you can’t choose to cast it for any other alternative costs. You can, however, pay additional costs, such as kicker costs. If the card has any mandatory additional costs, those must be paid to cast the spell.")
        ruling("2021-02-05", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player’s turn. In most cases, if you foretell a card that isn’t an instant (or doesn’t have flash), you’ll have to wait until your next turn to cast it.")
        ruling("2021-02-05", "Use the number of Islands you control as Spectral Deluge resolves to determine the value of X.")
    }
}
