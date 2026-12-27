package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDevour
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Jund = card("Jund") {
    colorIdentity = ""
    typeLine = "Plane — Alara"
    oracleText = "Whenever a player casts a creature spell that's black, red, or green, it gains devour 5. (As that creature enters, you may sacrifice any number of creatures. It enters with five times that many +1/+1 counters on it.)\nWhenever chaos ensues, create two 1/1 red Goblin creature tokens."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Creature.withAnyColor(Color.BLACK, Color.RED, Color.GREEN))
        effect = Effects.GrantReplacementEffect(EntersWithDevour(5), EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.CreateToken(
            1, 1, setOf(Color.RED), setOf("Goblin"), count = 2,
            imageUri = "https://cards.scryfall.io/normal/front/9/c/9cb4069a-0ec9-415d-8a2c-82f4a9f3ea2b.jpg?1783916647"
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "148"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/585fde63-4cb5-4235-8c95-2a7a511e7c3f.jpg?1783917215"
        ruling("2012-06-01", "Casting a multicolor spell will cause the first ability to trigger as long as that spell is black, red, or green. It can be other colors as well.")
        ruling("2012-06-01", "If the creature spell already has devour, you may sacrifice creatures using either ability. Each creature you sacrifice counts for only one devour ability. Under most circumstances, you'll pick the devour ability that gives the greatest number of +1/+1 counters.")
    }
}
