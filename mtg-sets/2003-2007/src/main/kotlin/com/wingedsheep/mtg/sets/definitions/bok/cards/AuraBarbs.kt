package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AuraBarbs = card("Aura Barbs") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "Each enchantment deals 2 damage to its controller, then each Aura attached to a creature deals 2 damage to the creature it's attached to."

    spell {
        val enchantment = EffectTarget.IterationEntity
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Enchantment),
            Effects.DealDamage(
                2, EffectTarget.PlayerRef(Player.ControllerOf("enchantment", enchantment)), damageSource = enchantment
            )
        ) then Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.Pipeline {
            val creature = gather(CardSource.Entity(EffectTarget.IterationEntity))
            val auras = gather(CardSource.AttachedTo(EffectTarget.IterationEntity, GameObjectFilter.Any.withSubtype("Aura")))
            run(Effects.ForEachInCollection(auras, Effects.DealDamage(2, creature.asTarget, damageSource = enchantment)))
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/132af2c2-2bae-4c05-9d61-a5777818a057.jpg?1783944193"
        ruling("2005-02-01", "The damage is dealt by the enchantments, not by Aura Barbs.")
    }
}
