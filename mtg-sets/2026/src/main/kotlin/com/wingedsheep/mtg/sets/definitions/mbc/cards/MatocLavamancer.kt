package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.targets.AnyTarget

val MatocLavamancer = card("Matoc, Lavamancer") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Barbarian Wizard"
    power = 2
    toughness = 3
    oracleText = "Whenever a source you control deals damage, if at least one permanent or player was dealt exactly " +
        "2 of that damage, exile the top card of your library. You may play it until the end of your next " +
        "turn.\n" +
        "{R}, {T}, Exile two cards from your graveyard: Matoc deals 2 damage to any other target."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl()).dealsDamage(exactly = 2, perSource = true)
        effect = Patterns.Exile.impulse(1, MayPlayExpiry.UntilEndOfNextTurn)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap, Costs.ExileFromGraveyard(2))
        val t = target(AnyTarget(filter = GameObjectFilter.Any.notSourceItself()))
        effect = Effects.DealDamage(2, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Filipe Pagliuso"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9acfac7e-11c9-4b5b-8cad-03923024d837.jpg?1792739922"
    }
}
