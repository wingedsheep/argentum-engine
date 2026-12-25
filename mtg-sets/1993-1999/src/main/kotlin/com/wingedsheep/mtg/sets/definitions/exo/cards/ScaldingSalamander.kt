package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ScaldingSalamander = card("Scalding Salamander") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Salamander"
    power = 2
    toughness = 1
    oracleText = "Whenever this creature attacks, you may have it deal 1 damage to each creature without flying " +
        "defending player controls."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.May(Patterns.Group.dealDamageToAll(
            1, GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING)
                .targetPlayerControls(EffectTarget.PlayerRef(Player.DefendingPlayer)))
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a0e9433-88d7-4bfc-99a0-ff47807fd594.jpg?1783946508"
        ruling("2004-10-04", "The ability triggers on the declaration of attackers and will resolve before blockers are declared.")
    }
}
