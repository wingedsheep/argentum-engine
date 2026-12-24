package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Squallmonger = card("Squallmonger") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Monger"
    power = 3
    toughness = 3
    oracleText = "{2}: This creature deals 1 damage to each creature with flying and each player. Any player may " +
        "activate this ability."

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)),
            Effects.DealDamage(1, EffectTarget.IterationEntity)
        ) then Effects.ForEachPlayer(Player.Each, Effects.DealDamage(1, EffectTarget.Controller))
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "276"
        artist = "Heather Hudson"
        flavorText = "\"Squall, gale, hurricane—it's all a matter of size . . . and price.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c845e1b8-6a39-456c-aa67-d180ae63e200.jpg?1783945917"
    }
}
