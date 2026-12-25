package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JhoiraWeatherlightCorsair = card("Jhoira, Weatherlight Corsair") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Pirate"
    power = 4
    toughness = 5
    oracleText = "Whenever Jhoira enters or attacks, target opponent reveals cards from the top of their library " +
        "until they reveal a historic permanent card. You put that card onto the battlefield under your " +
        "control and lose life equal to that permanent's mana value. That player puts the rest of the " +
        "revealed cards on the bottom of their library in a random order. (Artifacts, legendaries, and " +
        "Sagas are historic.)"

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        target(Targets.Opponent)
        effect = Effects.Pipeline {
            val (hit, revealed) = gatherUntilMatch(GameObjectFilter.Historic and GameObjectFilter.Permanent, player = Player.TargetOpponent)
            reveal(revealed)
            val entered = moveTracked(hit, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
            run(Effects.LoseLife(DynamicAmounts.manaValueOf(entered), EffectTarget.Controller))
            toLibraryBottom(exclude(revealed, hit), player = Player.TargetOpponent, order = CardOrder.Random)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Wayne Wu"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/1874c58d-00ce-4973-a318-50ce21d1a675.jpg?1789644258"
    }
}
