package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ProsshSkyraiderOfKher = card("Prossh, Skyraider of Kher") {
    manaCost = "{3}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Dragon"
    power = 5
    toughness = 5
    oracleText = "When you cast this spell, create X 0/1 red Kobold creature tokens named Kobolds of Kher Keep, " +
        "where X is the amount of mana spent to cast it.\n" +
        "Flying\n" +
        "Sacrifice another creature: Prossh gets +1/+0 until end of turn."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CreateToken(
            count = DynamicAmounts.manaSpentOnTriggeringSpell(),
            power = 0,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Kobold"),
            name = "Kobolds of Kher Keep",
            imageUri = "https://cards.scryfall.io/normal/front/d/0/d0d630b2-1e42-4cf7-bfa1-36d5c135877b.jpg?1789737548",
        )
    }

    activatedAbility {
        cost = Costs.SacrificeAnother(GameObjectFilter.Creature)
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "204"
        artist = "Todd Lockwood"
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc411c52-3ee2-4fe4-983d-3fa43b516237.jpg?1783939648"
        ruling("2020-11-10", "The first ability triggers when you cast Prossh, not when it enters the battlefield. This means that it will resolve before Prossh, so any Kobold tokens it creates will be put onto the battlefield before Prossh. If Prossh enters the battlefield without being cast, the ability will not trigger.")
        ruling("2020-11-10", "You can't choose to pay extra mana to cast a creature spell unless something instructs you to.")
        ruling("2020-11-10", "The amount of mana you spent to cast this creature is usually equal to its mana value. However, you also include any additional costs you pay, including the commander tax.")
    }
}
