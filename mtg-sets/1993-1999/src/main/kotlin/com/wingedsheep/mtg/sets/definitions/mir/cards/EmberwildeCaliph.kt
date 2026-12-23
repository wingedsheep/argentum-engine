package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EmberwildeCaliph = card("Emberwilde Caliph") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Djinn"
    power = 4
    toughness = 4
    oracleText = "Flying, trample\n" +
        "This creature attacks each combat if able.\n" +
        "Whenever this creature deals damage, you lose that much life."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    staticAbility { ability = MustAttack() }

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = Effects.LoseLife(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "262"
        artist = "Jennifer Law"
        flavorText = "The fire breathes while the air burns."
        imageUri = "https://cards.scryfall.io/normal/front/9/5/9598a9b4-15bb-4645-92ed-8eedef75dc24.jpg?1783947052"
    }
}
