package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TitaniumMan = card("Titanium Man") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Human Villain"
    power = 3
    toughness = 4
    oracleText = "Whenever Titanium Man attacks, choose one —\n" +
        "• Titanium Man gains flying until end of turn.\n" +
        "• Titanium Man deals 1 damage to any target."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = ModalEffect.chooseOne(
            mode("Gain flying until end of turn") {
                effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
            },
            mode("Deal 1 damage to any target") {
                val t = target(Targets.Any)
                effect = Effects.DealDamage(1, t)
            }
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "667"
        artist = "Eugene Maslovski"
        flavorText = "\"My armor was created with but one thought in mind . . . to smash Iron Man!\""
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2efb18be-250b-4f38-a0c3-9d674ea0225a.jpg?1783903057"
    }
}
