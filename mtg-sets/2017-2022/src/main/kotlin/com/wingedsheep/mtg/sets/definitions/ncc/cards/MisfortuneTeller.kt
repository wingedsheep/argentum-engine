package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MisfortuneTeller = card("Misfortune Teller") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Warlock"
    power = 3
    toughness = 1
    oracleText = "Deathtouch\n" +
        "Whenever this creature enters or deals combat damage to a player, exile target card from a " +
        "graveyard. If it was a creature card, create a 2/2 black Rogue creature token. If it was a land " +
        "card, create a Treasure token. Otherwise, you gain 3 life."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.dealsCombatDamage(Recipient.AnyPlayer))
        val t = target(TargetFilter.CardInGraveyard)
        effect = Effects.Exile(t) then
            Effects.If(Conditions.TargetMatchesFilter(GameObjectFilter.Creature, t), Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Rogue"),
            colors = setOf(Color.BLACK),
                imageUri = "https://cards.scryfall.io/normal/front/0/6/06e503b9-a822-4c42-b478-1f598bc5941d.jpg?1783922961"
            )) then
            Effects.If(
                Conditions.TargetMatchesFilter(GameObjectFilter.Land, t),
                Effects.CreateTreasure(),
                Effects.If(Conditions.Not(Conditions.TargetMatchesFilter(GameObjectFilter.Creature, t)), Effects.GainLife(3))
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/671634e1-8b32-453e-82b7-21864f988866.jpg?1783923366"
        ruling("2022-04-29", "If the card was both a land and a creature (such as Dryad Arbor), you will create both a Rogue token and a Treasure token.")
    }
}
