package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ChangedTargets
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Muck Drubb
 * {3}{B}{B}
 * Creature — Beast
 * 3/3
 *
 * Flash
 * When this creature enters, change the target of target spell that targets only a single creature
 * to this creature.
 * Madness {2}{B}
 *
 * "Targets only a single creature" counts objects, not targets (CR 115.9c): a Seeds of Strength
 * aimed three times at one creature qualifies, and then all three targets move here.
 */
val MuckDrubb = card("Muck Drubb") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Beast"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "When this creature enters, change the target of target spell that targets only a single creature to this creature.\n" +
        "Madness {2}{B} (If you discard this card, discard it into exile. When you do, cast it for its madness cost or put it into your graveyard.)"

    keywords(Keyword.FLASH)
    madness("{2}{B}")

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(TargetFilter.SpellOnStack.targetsOnly(GameObjectFilter.Creature))
        effect = Effects.ChangeTarget(to = EffectTarget.Self, changes = ChangedTargets.ALL)
        description = "When this creature enters, change the target of target spell that targets only a single creature to this creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "76"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5bda3fc-89e8-44c2-bcfb-d17064bbc391.jpg?1783943155"
    }
}
