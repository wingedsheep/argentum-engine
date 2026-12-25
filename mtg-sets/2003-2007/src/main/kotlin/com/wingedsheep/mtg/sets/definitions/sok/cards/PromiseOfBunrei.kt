package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PromiseOfBunrei = card("Promise of Bunrei") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "When a creature you control dies, sacrifice this enchantment. If you do, create four 1/1 " +
        "colorless Spirit creature tokens."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
        effect = Effects.IfYouDo(
            action = Effects.SacrificeTarget(EffectTarget.Self),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
            then = Effects.CreateToken(power = 1, toughness = 1, count = 4, creatureTypes = setOf("Spirit"), imageUri = "https://cards.scryfall.io/normal/front/3/e/3e55bca3-43a3-44a8-b673-b1d0cf3f203f.jpg?1783908450")
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "24"
        artist = "Stephen Tappin"
        flavorText = "\"I am not afraid to die today nor afraid of what death will bring.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1250735d-d43b-488f-bddf-ed10261a6382.jpg?1783944168"
        ruling("2018-03-16", "Promise of Bunrei's ability will trigger multiple times if multiple creatures die at once, but it will only be sacrificed once. You'll get only four Spirit tokens.")
    }
}
