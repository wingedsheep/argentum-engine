package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BriarPatch = card("Briar Patch") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature attacks you, it gets -1/-0 until end of turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)).attacks()
        effect = Effects.ModifyStats(-1, 0, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "232"
        artist = "Rebecca Guay"
        flavorText = "As easily as the dryads could close a fist, so could the branches and underbrush entangle."
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5913fc6-eeb0-411b-9264-1e75bea8489b.jpg?1783945929"
    }
}
