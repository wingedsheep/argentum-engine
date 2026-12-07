package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Timbermaw Larva — Zendikar #189
 * {3}{G} · Creature — Beast · 2/2
 *
 * Whenever this creature attacks, it gets +1/+1 until end of turn for each Forest you control.
 *
 * The Forest count (any land with the Forest subtype) is read once as the trigger resolves, Primal
 * Bellow's shape: Forests gained or lost later in the turn don't change the bonus.
 */
val TimbermawLarva = card("Timbermaw Larva") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks, it gets +1/+1 until end of turn for each Forest you control."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val forests = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype(Subtype.FOREST)).count()
        effect = Effects.ModifyStats(forests, forests, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "189"
        artist = "Matt Cavotta"
        flavorText = "\"You can't trust your eyes. A tree might look healthy, but its insides tell a different tale.\"\n" +
            "—Zahr Gada, Halimar expedition leader"
        imageUri = "https://cards.scryfall.io/normal/front/d/6/d68fc3bc-eb3b-4504-93a3-8943d07b23f8.jpg?1783942130"
    }
}
