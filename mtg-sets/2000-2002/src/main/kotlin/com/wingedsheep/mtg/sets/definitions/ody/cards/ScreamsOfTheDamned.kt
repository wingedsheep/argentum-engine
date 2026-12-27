package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ScreamsOfTheDamned = card("Screams of the Damned") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{1}{B}, Exile a card from your graveyard: This enchantment deals 1 damage to each creature and " +
        "each player."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.ExileFromGraveyard(1))
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.DealDamage(1, EffectTarget.IterationEntity)) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(1, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "160"
        artist = "Jerry Tiritilli"
        flavorText = "It's important to face your inner demons . . . unless they're the kind of demons that can kill you."
        imageUri = "https://cards.scryfall.io/normal/front/6/6/66cc53cf-13eb-4028-944d-a670ad30dbca.jpg?1783945239"
    }
}
