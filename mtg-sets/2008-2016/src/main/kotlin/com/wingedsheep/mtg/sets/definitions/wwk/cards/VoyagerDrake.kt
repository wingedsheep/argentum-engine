package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Voyager Drake
 * {3}{U}
 * Creature — Drake
 * 3/3
 *
 * Multikicker {U}
 * Flying
 * When this creature enters, up to X target creatures gain flying until end of turn, where X is
 * the number of times this creature was kicked.
 *
 * Same shape as [MarshalsAnthem]: multikicker records its payment count under
 * [ChoiceSlot.KICKED], and the self-entry trigger reads it as the dynamic cap of an "up to X"
 * target requirement. Unkicked, X is 0 and the trigger has nothing to target.
 */
val VoyagerDrake = card("Voyager Drake") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 3
    toughness = 3
    oracleText = "Multikicker {U} (You may pay an additional {U} any number of times as you cast this spell.)\n" +
        "Flying\n" +
        "When this creature enters, up to X target creatures gain flying until end of turn, where X is the number of times this creature was kicked."

    keywordAbility(KeywordAbility.multikicker("{U}"))
    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(
            TargetFilter.Creature,
            optional = true,
            dynamicMaxCount = DynamicAmounts.castChoice(ChoiceSlot.KICKED),
        )
        effect = Effects.ForEachTarget(
            Effects.GrantKeyword(Keyword.FLYING, EffectTarget.ContextTarget(0))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f6fb960-58cb-42db-975f-fd9329e852fd.jpg?1783942058"
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
    }
}
