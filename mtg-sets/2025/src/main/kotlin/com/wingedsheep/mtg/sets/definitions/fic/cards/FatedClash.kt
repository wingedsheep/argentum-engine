package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FatedClash = card("Fated Clash") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "You may cast this spell as though it had flash if a creature is attacking and a creature is " +
        "blocking.\n" +
        "Target creature you control and target creature an opponent controls each gain indestructible " +
        "until end of turn. Then destroy all creatures."

    conditionalFlash = Conditions.All(
        Conditions.AnyPlayerControls(GameObjectFilter.Creature.attacking()),
        Conditions.AnyPlayerControls(GameObjectFilter.Creature.blocking())
    )

    spell {
        val first = target(TargetFilter.CreatureYouControl)
        val second = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, first) then
            Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, second) then
            Patterns.Group.destroyAll(GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "449"
        artist = "Lius Lasahido"
        flavorText = "\"I'll show you who's the better man!\"\n—Seifer Almasy"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd84f688-a2bb-4f1e-ae24-1a5cf8a05445.jpg?1783904654"
    }
}
