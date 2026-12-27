package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TangleAsp = card("Tangle Asp") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Snake"
    power = 1
    toughness = 2
    oracleText = "Whenever this creature blocks or becomes blocked by a creature, destroy that creature at end of " +
        "combat."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(GameObjectFilter.Creature)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.Destroy(EffectTarget.TriggeringEntity)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Daren Bader"
        flavorText = "\"I have no fangs, yet I constantly bite. I have no scales, yet I slither through you. What am I?\"\n—Riddle of the viper's venom"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e13ac56-72a9-4605-b389-24d1cb712b3c.jpg?1783944388"
    }
}
