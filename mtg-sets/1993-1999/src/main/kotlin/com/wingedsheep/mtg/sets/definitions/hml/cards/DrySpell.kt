package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Dry Spell
 * {1}{B}
 * Sorcery
 * Dry Spell deals 1 damage to each creature and each player.
 */
val DrySpell = card("Dry Spell") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Dry Spell deals 1 damage to each creature and each player."
    spell {
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature), Effects.DealDamage(1, EffectTarget.IterationEntity)) then
            Effects.ForEachPlayer(Player.Each, Effects.DealDamage(1, EffectTarget.Controller))
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46a"
        artist = "Brian Snõddy"
        flavorText = "\"Wherever water is lacking, all things suffer.\"\n—Autumn Willow"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/547c10ea-8ace-4496-8b99-61863c0cec1b.jpg"
    }
}
