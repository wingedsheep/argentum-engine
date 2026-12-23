package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.div
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CatacombDragon = card("Catacomb Dragon") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever this creature becomes blocked by a nonartifact, non-Dragon creature, that creature gets " +
        "-X/-0 until end of turn, where X is half the creature's power, rounded down."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(GameObjectFilter.Creature.nonartifact().notSubtype(Subtype.DRAGON))
        effect = Effects.ModifyStats(
            -DynamicAmounts.nonNegative(DynamicAmounts.powerOf(EffectTarget.TriggeringEntity) / 2),
            DynamicAmounts.fixed(0),
            EffectTarget.TriggeringEntity
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "112"
        artist = "David O'Connor"
        imageUri = "https://cards.scryfall.io/normal/front/4/6/46daebe4-199e-4580-8a52-1aebc8492d8c.jpg?1783947097"
    }
}
