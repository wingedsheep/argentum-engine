package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CalculatingLich = card("Calculating Lich") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Wizard"
    power = 5
    toughness = 5
    oracleText = "Menace\n" +
        "Whenever a creature attacks one of your opponents, that player loses 1 life."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).attacks(setOf(AttackPredicate.DefenderIsPlayer))
        triggerRestriction = Conditions.PlayerIsOpponentOf(Player.DefendingPlayer)
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "742"
        artist = "Antonio José Manzanedo"
        flavorText = "\"We share a common enemy. Does that not make us friends?\""
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5dccdab-9dda-4964-9b1a-eec6d31c7995.jpg?1783922457"
    }
}
