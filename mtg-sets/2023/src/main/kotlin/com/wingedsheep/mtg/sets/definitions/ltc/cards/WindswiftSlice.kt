package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WindswiftSlice = card("Windswift Slice") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature you control deals damage equal to its power to target creature you don't control. " +
        "Create a number of 1/1 green Elf Warrior creature tokens equal to the amount of excess damage " +
        "dealt this way."

    spell {
        val yours = target(TargetFilter.CreatureYouControl)
        val theirs = target(TargetFilter(GameObjectFilter.Creature.youDontControl()))
        effect = Effects.Pipeline {
            val excess = runStoringNumber {
                Effects.DealDamage(DynamicAmounts.powerOf(yours), theirs, damageSource = yours, excessDamageVariable = it)
            }
            run(Effects.CreateToken(
                count = excess.amount,
                power = 1, toughness = 1, colors = setOf(Color.GREEN),
                creatureTypes = setOf("Elf", "Warrior"),
                imageUri = "https://cards.scryfall.io/normal/front/0/2/023f668a-a8e6-4fcb-98d1-30adf343f050.jpg?1783916056"
            ))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Narendra Bintara Adi"
        flavorText = "A shrill yell went up—they had been seen. There was a ring and clash of steel."
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8097193-1d32-4235-afd4-f6839602e4fb.jpg?1783916024"
        ruling("2023-06-16", "Even 1 damage dealt to a creature from a source with deathtouch is considered lethal damage, so any amount greater than that will cause excess damage to be dealt, even if the total amount of damage isn't greater than the creature's toughness. Note that a source of damage having deathtouch has no effect on damage dealt to planeswalkers.")
        ruling("2023-06-16", "Excess damage has been dealt to a creature if the damage dealt to it is greater than lethal damage. Usually, this means damage greater than its toughness, although damage already marked on the creature is taken into account.")
    }
}
