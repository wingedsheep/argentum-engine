package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GoroGoroAndSatoru = card("Goro-Goro and Satoru") {
    manaCost = "{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Goblin Human"
    power = 3
    toughness = 4
    oracleText = "Whenever one or more creatures you control that entered this turn deal combat damage to a player, " +
        "create a 5/5 red Dragon Spirit creature token with flying.\n" +
        "{1}{R}: Creatures you control gain haste until end of turn."

    triggeredAbility {
        trigger = Triggers.oneOrMore(GameObjectFilter.Creature.youControl().enteredThisTurn()).dealCombatDamageToAPlayer()
        effect = Effects.CreateToken(
            power = 5, toughness = 5, count = 1,
            creatureTypes = setOf("Dragon", "Spirit"),
            colors = setOf(Color.RED),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/a/4/a4c06e08-2026-471d-a6d0-bbb0f040420a.jpg?1783923715"
        )
    }

    activatedAbility {
        cost = Costs.Mana("{1}{R}")
        effect = Patterns.Group.grantKeywordToAll(Keyword.HASTE, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "445"
        artist = "Johannes Voss"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b661b53-2e58-4dcc-9100-fc00e0fdb606.jpg?1783917081"
        ruling("2023-04-14", "The set of creatures affected by the last ability is determined as that ability resolves. Creatures you begin to control later in the turn and permanents that become creatures later in the turn won’t gain haste. As long as Goro-Goro and Satoru is still on the battlefield under your control, it will gain haste.")
    }
}
