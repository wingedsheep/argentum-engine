package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PinkHorror = card("Pink Horror") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Demon Horror"
    power = 4
    toughness = 4
    oracleText = "Coruscating Flames — Whenever you cast an instant or sorcery spell, this creature deals 2 damage " +
        "to any target.\n" +
        "Split — When this creature dies, create two 2/2 blue and red Demon Horror creature tokens named " +
        "Blue Horror with \"Whenever you cast an instant or sorcery spell, this token deals 1 damage to any " +
        "target.\""

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 2,
            creatureTypes = setOf("Demon", "Horror"),
            colors = setOf(Color.BLUE, Color.RED),
            name = "Blue Horror",
            triggeredAbilities = listOf(TriggeredAbility.create(
                trigger = Triggers.you.casts(GameObjectFilter.InstantOrSorcery),
                targetRequirement = Targets.Any,
                effect = Effects.DealDamage(1, EffectTarget.ContextTarget(0))
            )),
            imageUri = "https://cards.scryfall.io/normal/front/4/a/4a3d2013-e10c-49aa-adf6-4a3a141e48ce.jpg?1783920657"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "136"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/6831de3d-b8d8-4c44-84e2-dbde719d733d.jpg?1783920837"
    }
}
