package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DenyTheWitch = card("Deny the Witch") {
    manaCost = "{1}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Instant"
    oracleText = "Counter target spell, activated ability, or triggered ability. Its controller loses life equal to " +
        "the number of creatures you control."

    spell {
        target(TargetFilter.SpellOrAbilityOnStack)
        effect = Effects.CounterSpellOrAbility() then
            Effects.LoseLife(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count(), EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "116"
        artist = "Games Workshop"
        flavorText = "\"This heresy cannot stand!\""
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3e5b091-2aa7-4aca-9855-bb802d3d563e.jpg?1783920857"
    }
}
