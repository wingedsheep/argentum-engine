package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpellpyrePhoenix = card("Spellpyre Phoenix") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 4
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, you may return target instant or sorcery card with a cycling ability " +
        "from your graveyard to your hand.\n" +
        "At the beginning of each end step, if you cycled two or more cards this turn, return this card " +
        "from your graveyard to your hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        val t = target(TargetFilter.InstantOrSorceryInYourGraveyard.withCycling())
        effect = Effects.ReturnToHand(t)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        triggerZone = Zone.GRAVEYARD
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.cardsCycledThisTurn(), ComparisonOperator.GTE, 2)
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f492c4f5-27b7-4f09-a3af-2fb1aeac50d5.jpg?1783931212"
        ruling("2020-04-17", "You can cycle a card even if it has a triggered ability from cycling that won't have a legal target. This is because the cycling ability and the triggered ability are separate. This also means that if either ability is countered (with Disallow, for example), the other ability will still resolve.")
        ruling("2020-04-17", "If you somehow cycle a card, return it to your hand, and cycle it a second time in one turn, Spellpyre Phoenix's last ability counts each time you cycled it and returns to your hand.")
        ruling("2020-04-17", "Some cards with cycling have an ability that triggers when you cycle them, and some cards have an ability that triggers whenever you cycle any card. These triggered abilities resolve before you draw from the cycling ability.")
        ruling("2020-04-17", "Spellpyre Phoenix's last ability checks the entire turn. Cards you cycled before Spellpyre Phoenix was put into your graveyard count.")
        ruling("2020-04-17", "Triggered abilities from cycling a card and the cycling ability itself aren't spells. Effects that interact with spells (such as that of Cancel) won't affect them.")
    }
}
