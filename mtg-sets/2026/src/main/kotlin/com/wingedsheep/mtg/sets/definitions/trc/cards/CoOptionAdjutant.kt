package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CoOptionAdjutant = card("Co-Option Adjutant") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Borg"
    power = 3
    toughness = 3
    oracleText = "Artifact creatures you control have \"Whenever this creature deals combat damage to a player, draw " +
        "a card.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer),
                effect = Effects.DrawCards(1)
            ),
            filter = GroupFilter(GameObjectFilter.ArtifactCreature.youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Aaron J. Riley"
        flavorText = "The heart of every Borg vessel—the grit around which they form a geometrically perfect pearl—is a captured ship of at least passing technological interest."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cdb88301-f421-4411-be3a-bdfc83906c17.jpg?1793020914"
    }
}
