package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DaredevilFearlessFighter = card("Daredevil, Fearless Fighter") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "Whenever a source you control deals damage to you, Daredevil deals that much damage to target " +
        "opponent.\n" +
        "Whenever Daredevil attacks, exile the top card of your library. Daredevil deals damage to you " +
        "equal to that card's mana value. You may play it this turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.youControl()).dealsDamage(Recipient.You)
        val t = target(Targets.Opponent)
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), t)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            exile(top)
            run(Effects.DealDamage(DynamicAmounts.manaValueOf(top.asTarget), EffectTarget.Controller))
            run(Effects.GrantMayPlayFromExile(top))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "685"
        artist = "David Seeley"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5cf63bd-66db-48b4-87b9-0d0e923e1e42.jpg?1783903051"
    }
}
