package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val BismuthMindrender = card("Bismuth Mindrender") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Eldrazi"
    power = 4
    toughness = 3
    oracleText = "Devoid (This card has no color.)\n" +
        "Menace\n" +
        "Whenever this creature deals combat damage to a player, that player exiles cards from the top of " +
        "their library until they exile a nonland card. You may cast that card by paying life equal to the " +
        "spell's mana value rather than paying its mana cost."

    keywords(Keyword.DEVOID, Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val (nonland, seen) = gatherUntilMatch(GameObjectFilter.Nonland, Player.TriggeringPlayer)
            exile(seen, Player.TriggeringPlayer)
            run(Effects.CastFromCollectionByPaying(nonland, Costs.additional.PayLifeEqualToManaValueOfSpell))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Maxime Minard"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d1ee8ead-df6a-4c02-83f7-2902d97132b8.jpg?1783911423"
        ruling("2024-06-07", "A card with devoid is just colorless. It's not colorless and the colors of mana in its mana cost.")
        ruling("2024-06-07", "Devoid doesn't affect the color identity of the card for the purposes of the Commander variant. For example, while Abstruse Appropriation is colorless because it has devoid, its color identity is still white and black, and it can't be included in a Commander deck where the commander's color identity doesn't include both white and black.")
        ruling("2024-06-07", "If a spell you cast this way has {X} in its mana cost, you must choose 0 as the value of X when casting it.")
        ruling("2024-06-07", "Other cards and abilities can give a card with devoid a color. If that happens, it's just the new color, not that color and colorless.")
        ruling("2024-06-07", "Devoid works in all zones, not just on the battlefield.")
        ruling("2024-06-07", "If you cast a spell for another cost \"rather than paying its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker costs. If the spell has any mandatory additional costs, those must be paid to cast it.")
        ruling("2024-06-07", "If you choose not to cast the card, it remains in exile.")
        ruling("2024-06-07", "If a card loses devoid, it will still be colorless. This is because effects that change an object's color (like the one created by devoid) are considered before the object loses devoid.")
        ruling("2024-06-07", "You choose whether or not to cast the exiled card as Bismuth Mindrender's triggered ability resolves. If you do, you do so as part of the resolution of that ability. You can't wait to cast it later in the turn. Timing restrictions based on the card's type are ignored.")
    }
}
