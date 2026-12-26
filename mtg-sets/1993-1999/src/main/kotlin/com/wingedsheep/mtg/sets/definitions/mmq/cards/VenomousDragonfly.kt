package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VenomousDragonfly = card("Venomous Dragonfly") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Whenever this creature blocks or becomes blocked by a creature, destroy that creature at end of " +
        "combat."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature)
        effect = Effects.CreateDelayedTrigger(step = Step.END_COMBAT, effect = Effects.Destroy(EffectTarget.TriggeringEntity))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "282"
        artist = "Tom Wänerstrand"
        flavorText = "A pretty little death is still death."
        imageUri = "https://cards.scryfall.io/normal/front/4/7/479fc902-ce94-4a6b-af87-4645387a46c6.jpg?1783945916"
    }
}
