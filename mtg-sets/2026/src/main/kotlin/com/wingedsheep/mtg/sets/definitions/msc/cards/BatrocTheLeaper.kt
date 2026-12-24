package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BatrocTheLeaper = card("Batroc the Leaper") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Villain"
    power = 2
    toughness = 2
    oracleText = "Multikicker {2} (You may pay an additional {2} any number of times as you cast this spell.)\n" +
        "Batroc enters with a +1/+1 counter on him for each time he was kicked.\n" +
        "When Batroc enters, he deals damage equal to his power to each of up to X targets, where X is the " +
        "number of times he was kicked."

    keywordAbility(KeywordAbility.multikicker("{2}"))

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castChoice(ChoiceSlot.KICKED)))

    triggeredAbility {
        trigger = Triggers.self.enters()
        targets(Targets.AnyUpTo(DynamicAmounts.castChoice(ChoiceSlot.KICKED)))
        effect = Effects.ForEachTarget(
            Effects.DealDamage(DynamicAmounts.powerOf(EffectTarget.Self), EffectTarget.ContextTarget(0))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Lucio Parrillo"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e34e33ea-042e-409c-b304-52644ec5b1f5.jpg?1783903286"
    }
}
